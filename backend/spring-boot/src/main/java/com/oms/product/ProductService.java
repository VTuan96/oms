package com.oms.product;

import com.oms.basket.BasketRepository;
import com.oms.common.ConflictException;
import com.oms.common.PagedResponse;
import com.oms.product.dto.ProductRequest;
import com.oms.product.dto.ProductResponse;
import com.oms.product.dto.ProductStockEventResponse;
import com.oms.product.dto.VariantRequest;
import com.oms.product.dto.VariantResponse;
import com.oms.product.dto.VariantListItem;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final Set<BigDecimal> VALID_POWERS = Set.of(
        new BigDecimal("0"), new BigDecimal("0.25"), new BigDecimal("0.5"), new BigDecimal("0.75"),
        new BigDecimal("1"), new BigDecimal("1.25"), new BigDecimal("1.5"), new BigDecimal("1.75"),
        new BigDecimal("2"), new BigDecimal("2.25"), new BigDecimal("2.5"), new BigDecimal("2.75"),
        new BigDecimal("3"), new BigDecimal("3.25"), new BigDecimal("3.5"), new BigDecimal("3.75"),
        new BigDecimal("4"), new BigDecimal("4.25"), new BigDecimal("4.5"), new BigDecimal("4.75"),
        new BigDecimal("5"), new BigDecimal("5.25"), new BigDecimal("5.5"), new BigDecimal("5.75"),
        new BigDecimal("6"), new BigDecimal("6.25"), new BigDecimal("6.5"), new BigDecimal("6.75"),
        new BigDecimal("7"), new BigDecimal("7.25"), new BigDecimal("7.5"), new BigDecimal("7.75"),
        new BigDecimal("8")
    );

    private static final Set<BigDecimal> VALID_DIA = Set.of(
        new BigDecimal("14.0"), new BigDecimal("14.2"), new BigDecimal("14.5")
    );

    private static final Set<BigDecimal> VALID_GDIA = Set.of(
        new BigDecimal("12.6"), new BigDecimal("12.7"), new BigDecimal("12.9"),
        new BigDecimal("13.0"), new BigDecimal("13.1"), new BigDecimal("13.2"),
        new BigDecimal("13.3"), new BigDecimal("13.6"), new BigDecimal("13.65"),
        new BigDecimal("13.9")
    );

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");

    private final ProductRepository productRepository;
    private final BasketRepository basketRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductStockEventRepository productStockEventRepository;

    public ProductService(ProductRepository productRepository, BasketRepository basketRepository, ProductVariantRepository productVariantRepository, ProductStockEventRepository productStockEventRepository) {
        this.productRepository = productRepository;
        this.basketRepository = basketRepository;
        this.productVariantRepository = productVariantRepository;
        this.productStockEventRepository = productStockEventRepository;
    }

    private void validateVariants(List<VariantRequest> variants) {
        Set<BigDecimal> seen = new HashSet<>();
        for (VariantRequest v : variants) {
            boolean valid = VALID_POWERS.stream().anyMatch(p -> p.compareTo(v.power()) == 0);
            if (!valid)
                throw new IllegalArgumentException("Invalid power value: " + v.power());
            if (!seen.add(v.power().stripTrailingZeros()))
                throw new IllegalArgumentException("Duplicate power value: " + v.power());
        }
    }

    private void validateMetadata(Map<String, String> metadata) {
        String color = metadata.get("packaging_color");
        if (color != null && !HEX_COLOR.matcher(color).matches())
            throw new IllegalArgumentException("Invalid packaging_color: must match #RRGGBB");
    }

    void validateLensGeometry(ProductRequest request, ProductType type) {
        if (type == ProductType.ACCESSORIES) {
            // Null out lens geometry fields for ACCESSORIES — ignore whatever was submitted
            request.setDia(null);
            request.setGdia(null);
            request.setGdiaType(null);
            return;
        }

        // CONTACT_LENS validation
        if (request.getDia() != null) {
            boolean validDia = VALID_DIA.stream().anyMatch(v -> v.compareTo(request.getDia()) == 0);
            if (!validDia) {
                throw new IllegalArgumentException("Invalid dia value: must be one of [14.0, 14.2, 14.5]");
            }
        }

        if (request.getGdia() != null) {
            boolean validGdia = VALID_GDIA.stream().anyMatch(v -> v.compareTo(request.getGdia()) == 0);
            if (!validGdia) {
                throw new IllegalArgumentException(
                    "Invalid gdia value: must be one of [12.6, 12.7, 12.9, 13.0, 13.1, 13.2, 13.3, 13.6, 13.65, 13.9]");
            }
        }

        if (request.getGdiaType() != null) {
            // GDiaType is already an enum — if deserialization succeeded it's valid.
            // This check guards against any future string-based path.
            boolean validGdiaType = false;
            for (GDiaType g : GDiaType.values()) {
                if (g == request.getGdiaType()) {
                    validGdiaType = true;
                    break;
                }
            }
            if (!validGdiaType) {
                throw new IllegalArgumentException(
                    "Invalid gdia_type value: must be one of [NON_ENLARGING, SLIGHTLY_ENLARGING, MEDIUM_ENLARGING, LARGE_ENLARGING]");
            }
        }
    }

    @Retryable(retryFor = OptimisticLockingFailureException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))
    @Transactional
    public void syncTotalQuantity(Product product) {
        if (product.getType() == ProductType.ACCESSORIES) {
            return;
        }
        List<ProductVariant> variants = productVariantRepository.findByProductId(product.getId());
        int total = variants.stream()
            .mapToInt(ProductVariant::getQuantity)
            .sum();
        product.setTotalQuantity(total);
        productRepository.save(product);
    }

    private void mergeVariants(Product product, List<VariantRequest> submitted) {
        List<ProductVariant> existingVariants = productVariantRepository.findByProductId(product.getId());

        Set<String> submittedIds = submitted.stream()
            .filter(v -> v.id() != null).map(VariantRequest::id)
            .collect(Collectors.toSet());

        // delete removed variants — guard against active basket references
        for (ProductVariant existing : existingVariants) {
            if (!submittedIds.contains(existing.getId())) {
                if (basketRepository.existsByVariantId(existing.getId()))
                    throw new ConflictException("Cannot remove variant " + existing.getId()
                        + ": referenced by active basket items");
                productVariantRepository.delete(existing);
            }
        }

        // Reload after deletions
        List<ProductVariant> remainingVariants = productVariantRepository.findByProductId(product.getId());

        for (VariantRequest req : submitted) {
            boolean valid = VALID_POWERS.stream().anyMatch(p -> p.compareTo(req.power()) == 0);
            if (!valid)
                throw new IllegalArgumentException("Invalid power value: " + req.power());
            if (req.id() != null) {
                remainingVariants.stream()
                    .filter(v -> v.getId().equals(req.id()))
                    .findFirst()
                    .ifPresent(v -> {
                        v.setQuantity(req.quantity());
                        productVariantRepository.save(v);
                    });
            } else {
                ProductVariant nv = new ProductVariant();
                nv.setProductId(product.getId());
                nv.setPower(req.power());
                nv.setQuantity(req.quantity());
                productVariantRepository.save(nv);
            }
        }

        // duplicate-power check after merge
        List<ProductVariant> finalVariants = productVariantRepository.findByProductId(product.getId());
        List<VariantRequest> merged = finalVariants.stream()
            .map(v -> new VariantRequest(v.getId(), v.getPower(), v.getQuantity()))
            .toList();
        validateVariants(merged);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.findByCode(request.getCode()).isPresent()) {
            throw new IllegalArgumentException("Product code already exists");
        }

        ProductType type = request.getType() != null ? request.getType() : ProductType.CONTACT_LENS;

        if (type == ProductType.CONTACT_LENS) {
            if (request.getVariants().isEmpty())
                throw new IllegalArgumentException("CONTACT_LENS product must have at least one variant");
            validateVariants(request.getVariants());
        } else {
            // ACCESSORIES
            if (!request.getVariants().isEmpty())
                throw new IllegalArgumentException("ACCESSORIES product must not have variants");
            if (request.getTotalQuantity() == null)
                throw new IllegalArgumentException("ACCESSORIES product must have a totalQuantity");
        }

        validateMetadata(request.getMetadata());
        validateLensGeometry(request, type);

        Product product = new Product();
        product.setName(request.getName());
        product.setCode(request.getCode());
        product.setPrice(request.getPrice());
        product.setType(type);
        product.setAttributes(request.getAttributes());
        product.setMetadata(request.getMetadata());

        if (type == ProductType.CONTACT_LENS) {
            product.setDia(request.getDia());
            product.setGdia(request.getGdia());
            product.setGdiaType(request.getGdiaType());
            Product saved = productRepository.save(product);
            for (VariantRequest vr : request.getVariants()) {
                ProductVariant pv = new ProductVariant();
                pv.setProductId(saved.getId());
                pv.setPower(vr.power());
                pv.setQuantity(vr.quantity());
                productVariantRepository.save(pv);
            }
            syncTotalQuantity(saved);
            return toResponse(saved);
        } else {
            product.setTotalQuantity(request.getTotalQuantity());
            Product saved = productRepository.save(product);
            return toResponse(saved);
        }
    }

    public ProductResponse findById(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
        return toResponse(product);
    }

    @Transactional
    public ProductResponse update(String id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));

        ProductType type = request.getType() != null ? request.getType() : ProductType.CONTACT_LENS;

        validateMetadata(request.getMetadata());
        validateLensGeometry(request, type);

        product.setName(request.getName());
        product.setCode(request.getCode());
        product.setPrice(request.getPrice());
        product.setType(type);
        product.setAttributes(request.getAttributes());
        product.setMetadata(request.getMetadata());

        if (type == ProductType.CONTACT_LENS) {
            product.setDia(request.getDia());
            product.setGdia(request.getGdia());
            product.setGdiaType(request.getGdiaType());
            if (!request.getVariants().isEmpty()) {
                mergeVariants(product, request.getVariants());
            }
            List<ProductVariant> currentVariants = productVariantRepository.findByProductId(product.getId());
            if (currentVariants.isEmpty())
                throw new IllegalArgumentException("CONTACT_LENS product must have at least one variant");
            Product saved = productRepository.save(product);
            syncTotalQuantity(saved);
            return toResponse(saved);
        } else {
            // ACCESSORIES
            if (!request.getVariants().isEmpty())
                throw new IllegalArgumentException("ACCESSORIES product must not have variants");
            if (request.getTotalQuantity() == null)
                throw new IllegalArgumentException("ACCESSORIES product must have a totalQuantity");
            product.setTotalQuantity(request.getTotalQuantity());
            Product saved = productRepository.save(product);
            return toResponse(saved);
        }
    }

    public PagedResponse<ProductResponse> filter(String name, String code, Boolean inStock, List<BigDecimal> power, ProductType type, java.math.BigDecimal dia, java.math.BigDecimal gdia, GDiaType gdiaType, Pageable pageable) {
        Specification<Product> spec = ProductSpecification.withFilters(name, code, inStock, power, type, dia, gdia, gdiaType);
        Page<Product> page = productRepository.findAll(spec, pageable);
        List<ProductResponse> list = page.getContent().stream().map(this::toResponse).toList();
        return PagedResponse.of(list, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    public PagedResponse<VariantListItem> filterVariants(String name, String code, Boolean inStock, List<BigDecimal> power, Pageable pageable) {
        Specification<ProductVariant> spec = ProductVariantSpecification.withFilters(name, code, inStock, power);

        // Fetch all matching variants (filtered), then sort in-memory by product name + power.
        // We use findAll(spec) without pagination first to get the full filtered set,
        // then apply sorting and manual pagination. This avoids the N+1 product lookup
        // issue while keeping the sort correct across pages.
        List<ProductVariant> allVariants = productVariantRepository.findAll(spec);

        // Build a product cache to avoid repeated DB lookups during sort and mapping
        Map<String, Product> productCache = allVariants.stream()
            .map(ProductVariant::getProductId)
            .distinct()
            .collect(Collectors.toMap(
                id -> id,
                id -> productRepository.findById(id).orElse(null),
                (a, b) -> a
            ));

        // Sort by product name (ascending), then by power (ascending)
        List<ProductVariant> sortedVariants = allVariants.stream()
            .sorted((v1, v2) -> {
                Product p1 = productCache.get(v1.getProductId());
                Product p2 = productCache.get(v2.getProductId());
                String name1 = p1 != null && p1.getName() != null ? p1.getName() : "";
                String name2 = p2 != null && p2.getName() != null ? p2.getName() : "";
                int nameCompare = name1.compareTo(name2);
                if (nameCompare != 0) return nameCompare;
                return v1.getPower().compareTo(v2.getPower());
            })
            .toList();

        // Apply pagination
        int pageNumber = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        int start = pageNumber * pageSize;
        int end = Math.min(start + pageSize, sortedVariants.size());

        List<VariantListItem> list = (start >= sortedVariants.size())
            ? List.of()
            : sortedVariants.subList(start, end).stream().map(v -> {
                Product p = productCache.get(v.getProductId());
                String productName = p != null ? p.getName() : "";
                String productCode = p != null ? p.getCode() : "";
                int productPrice = p != null ? p.getPrice() : 0;
                String packagingColor = (p != null && p.getMetadata() != null) ?
                    p.getMetadata().get("packaging_color") : null;
                return new VariantListItem(
                    v.getId(),
                    v.getProductId(),
                    productName,
                    productCode,
                    productPrice,
                    packagingColor,
                    v.getPower(),
                    v.getQuantity()
                );
            }).toList();

        return PagedResponse.of(list, pageNumber, pageSize, sortedVariants.size());
    }

    public ProductResponse adjustStock(String productId, int adjustment) {
        throw new UnsupportedOperationException("Stock is now managed via product variants. Use variant quantities instead.");
    }

    public void delete(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
        productRepository.delete(product);
    }

    public PagedResponse<ProductStockEventResponse> getInventoryHistory(String productId, String variantId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new EntityNotFoundException("Product not found: " + productId);
        }
        Page<ProductStockEvent> page = variantId != null
            ? productStockEventRepository.findByProductIdAndVariantIdOrderByCreatedAtDesc(productId, variantId, pageable)
            : productStockEventRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable);

        // Compute quantityBefore / quantityAfter for each event on this page.
        // Strategy: fetch current stock, then sum all deltas from events NEWER than the
        // oldest event on this page to reconstruct the running quantity at each point.
        // Since events are sorted desc, the oldest on this page is the last element.
        // We walk the page list in reverse (oldest→newest) and track a running quantity.

        // Current stock
        int currentStock;
        if (variantId != null) {
            currentStock = productVariantRepository.findById(variantId)
                .map(com.oms.product.ProductVariant::getQuantity).orElse(0);
        } else {
            currentStock = productRepository.findById(productId)
                .map(Product::getTotalQuantity).orElse(0);
        }

        // Sum of all deltas from events NEWER than the oldest event on this page
        // = currentStock minus sum of deltas of events on this page and older
        // Simpler: sum deltas of all events on this page to get the net change this page covers,
        // then the quantityAfter of the newest event on this page = currentStock - (sum of deltas
        // of all events newer than this page).
        // We need: sum of deltas of events on pages 0..pageNumber-1 (newer pages).
        // Fetch all events up to (but not including) this page's oldest event.
        // Easiest: fetch all events for this product/variant, compute prefix sums.

        List<ProductStockEvent> allEvents = variantId != null
            ? productStockEventRepository.findByProductIdAndVariantIdOrderByCreatedAtDesc(productId, variantId, org.springframework.data.domain.Pageable.unpaged()).getContent()
            : productStockEventRepository.findByProductIdOrderByCreatedAtDesc(productId, org.springframework.data.domain.Pageable.unpaged()).getContent();

        // Build a map from event id → quantityAfter by walking oldest→newest
        // allEvents is desc, so reverse it
        java.util.List<ProductStockEvent> ascending = new java.util.ArrayList<>(allEvents);
        java.util.Collections.reverse(ascending);

        // quantityAfter of the very last (most recent) event = currentStock
        // Walk from oldest to newest accumulating
        int running = currentStock;
        // First pass: assign quantityAfter to each event (oldest first)
        // quantityAfter[i] = sum of deltas[0..i] + initial (before all events)
        // We know quantityAfter of the last event = currentStock
        // So initial = currentStock - sum(all deltas)
        int totalDelta = ascending.stream().mapToInt(ProductStockEvent::getDelta).sum();
        int initial = currentStock - totalDelta; // stock before any recorded event

        java.util.Map<String, int[]> beforeAfter = new java.util.LinkedHashMap<>();
        running = initial;
        for (ProductStockEvent e : ascending) {
            int before = running;
            int after = running + e.getDelta();
            beforeAfter.put(e.getId(), new int[]{before, after});
            running = after;
        }

        List<ProductStockEventResponse> list = page.getContent().stream().map(e -> {
            ProductStockEventResponse r = new ProductStockEventResponse();
            r.setId(e.getId());
            r.setProductId(e.getProductId());
            r.setVariantId(e.getVariantId());
            r.setDelta(e.getDelta());
            int[] ba = beforeAfter.getOrDefault(e.getId(), new int[]{0, 0});
            r.setQuantityBefore(ba[0]);
            r.setQuantityAfter(ba[1]);
            r.setSource(e.getSource().name());
            r.setSourceReferenceId(e.getSourceReferenceId());
            r.setCreatedAt(e.getCreatedAt().toString());
            return r;
        }).toList();
        return PagedResponse.of(list, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    public ProductResponse toResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setCode(product.getCode());
        response.setPrice(product.getPrice());
        response.setType(product.getType());
        response.setAttributes(product.getAttributes());
        response.setMetadata(product.getMetadata());
        response.setTotalQuantity(product.getTotalQuantity());
        response.setDia(product.getDia());
        response.setGdia(product.getGdia());
        response.setGdiaType(product.getGdiaType());
        List<ProductVariant> variants = productVariantRepository.findByProductId(product.getId());
        response.setVariants(
            variants.stream()
                .map(v -> new VariantResponse(v.getId(), v.getPower(), v.getQuantity()))
                .toList()
        );
        return response;
    }
}
