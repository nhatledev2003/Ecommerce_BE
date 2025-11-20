package com.example.ecommerce_be.service;

import com.example.ecommerce_be.model.Brand;
import com.example.ecommerce_be.repository.BrandRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class BrandService {
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private com.example.ecommerce_be.service.CloudinaryService cloudinaryService;

    public List<Brand> getAllBrands() {
        return brandRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Brand getBrandById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
    }

    public Brand createBrand(Brand brand, MultipartFile file) {
        brand.setLogo(cloudinaryService.uploadFile(file, "Logo"));
        return brandRepository.save(brand);
    }

    public Brand updateBrand(Long id, Brand brand, MultipartFile file) {
        Brand existingBrand = getBrandById(id);
        existingBrand.setName(brand.getName());

        if (file != null) {
            existingBrand.setLogo(cloudinaryService.uploadFile(file, "Logo"));
        }

        return brandRepository.save(existingBrand);
    }

    public void deleteBrand(Long id) {
        brandRepository.deleteById(id);
    }
}