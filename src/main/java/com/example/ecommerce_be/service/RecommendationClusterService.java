package com.example.ecommerce_be.service;
import com.example.ecommerce_be.model.Order;
import com.example.ecommerce_be.model.OrderDetail;
import com.example.ecommerce_be.model.Product;
import com.example.ecommerce_be.repository.OrderRepository;
import com.example.ecommerce_be.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import smile.clustering.KMeans;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationClusterService {

    @Autowired
    private final OrderRepository orderRepository;

    @Autowired
    private final ProductRepository productRepository;

    // Mapping for recommendations based on orders
    private Map<Long, List<Long>> orderBasedRecommendations = new HashMap<>();

    // Mapping for clustering AI
    private Map<Long, Integer> clusterByProductId = new HashMap<>();
    private Map<Integer, List<Long>> clusterProducts = new HashMap<>();

    @PostConstruct
    public void initialize() {
        rebuildRecommendations();
    }

    public void rebuildRecommendations() {
        List<Order> paidOrders = orderRepository.findByPstatus("Success");

        Map<Long, Set<Long>> productToProducts = new HashMap<>();

        for (Order order : paidOrders) {
            List<OrderDetail> details = order.getOrderDetails();
            List<Long> productIds = details.stream()
                    .map(detail -> detail.getProduct().getId())
                    .distinct()
                    .collect(Collectors.toList());

            for (Long pid : productIds) {
                productToProducts.putIfAbsent(pid, new HashSet<>());
                for (Long otherPid : productIds) {
                    if (!pid.equals(otherPid)) {
                        productToProducts.get(pid).add(otherPid);
                    }
                }
            }
        }

        // Convert to List<Long>
        orderBasedRecommendations = productToProducts.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> new ArrayList<>(e.getValue())
                ));

        // Then build AI Clustering too
        buildClusters();
    }

    private void buildClusters() {
        List<Product> products = productRepository.findAll();

        if (products.isEmpty()) {
            System.out.println("No products to cluster.");
            return;
        }

        double[][] features = products.stream()
                .map(p -> new double[]{
                        p.getPrice() != null ? p.getPrice().doubleValue() : 0.0
                })
                .toArray(double[][]::new);

        int k = Math.max(1, Math.min(10, products.size() / 5)); // Choose number of clusters
        KMeans kmeans = KMeans.fit(features, k);

        clusterByProductId.clear();
        clusterProducts.clear();

        for (int i = 0; i < products.size(); i++) {
            long productId = products.get(i).getId();
            int clusterId = kmeans.y[i];

            clusterByProductId.put(productId, clusterId);
            clusterProducts
                    .computeIfAbsent(clusterId, x -> new ArrayList<>())
                    .add(productId);
        }

        System.out.println("Finished building clusters! 🚀");
    }

    public List<Product> getRecommendations(Long productId) {
        List<Long> recommendedIds = new ArrayList<>();

        // 1. Add based on orders
        List<Long> orderBased = orderBasedRecommendations.getOrDefault(productId, Collections.emptyList());
        recommendedIds.addAll(orderBased);

        // 2. Expand based on AI if needed
        if (recommendedIds.size() < 5) {
            Integer clusterId = clusterByProductId.get(productId);
            if (clusterId != null) {
                List<Long> clusterRelated = clusterProducts.getOrDefault(clusterId, Collections.emptyList());
                for (Long id : clusterRelated) {
                    if (recommendedIds.size() >= 10) break;
                    if (!id.equals(productId)) { // Don't recommend itself
                        recommendedIds.add(id);
                    }
                }
            }
        }

        // Remove duplicates while maintaining order
        Set<Long> uniqueRecommendedIds = new LinkedHashSet<>(recommendedIds);

        // Convert Set back to List
        recommendedIds = new ArrayList<>(uniqueRecommendedIds);

        // Fetch products using the IDs
        List<Product> products = productRepository.findAllById(recommendedIds);

        // Sort the fetched products to match the order of the original IDs
        List<Long> finalRecommendedIds = recommendedIds;
        products.sort(Comparator.comparingLong(p -> finalRecommendedIds.indexOf(p.getId())));

        return products;
    }

    public void rebuild() {
        rebuildRecommendations();
    }
}