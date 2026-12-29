package com.soumith.producthub.service;

import com.soumith.producthub.client.FakeStoreClient;
import com.soumith.producthub.dto.*;
import com.soumith.producthub.entity.Product;
import com.soumith.producthub.exception.ProductNotFoundException;
import com.soumith.producthub.repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProductService {
    private final ProductRepository repository; private final FakeStoreClient fakeStore;
    public ProductService(ProductRepository repository, FakeStoreClient fakeStore) { this.repository=repository; this.fakeStore=fakeStore; }
    public ProductResponse create(ProductRequest r) { return ProductResponse.from(repository.save(new Product(r.title().trim(),r.price(),r.category().trim(),r.description().trim(),blankToNull(r.imageUrl())))); }
    @Transactional(readOnly=true)
    public Page<ProductResponse> findAll(Pageable pageable, String keyword, String category) {
        String normalizedKeyword = blankToNull(keyword);
        String normalizedCategory = blankToNull(category);
        return repository.search(normalizedKeyword, normalizedCategory, pageable)
                .map(ProductResponse::from);
    }
    @Transactional(readOnly=true) public ProductResponse findOne(Long id) { return ProductResponse.from(getEntity(id)); }
    public ProductResponse update(Long id, ProductRequest r) { Product p=getEntity(id); p.setTitle(r.title().trim()); p.setPrice(r.price()); p.setCategory(r.category().trim()); p.setDescription(r.description().trim()); p.setImageUrl(blankToNull(r.imageUrl())); return ProductResponse.from(repository.save(p)); }
    public void delete(Long id) { repository.delete(getEntity(id)); }
    @Transactional(readOnly=true) public List<FakeStoreClient.RemoteProduct> fakeStoreAll() { return fakeStore.findAll(); }
    @Transactional(readOnly=true) public FakeStoreClient.RemoteProduct fakeStoreById(Long id) { return fakeStore.findById(id); }
    private Product getEntity(Long id) { return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id)); }
    private String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
