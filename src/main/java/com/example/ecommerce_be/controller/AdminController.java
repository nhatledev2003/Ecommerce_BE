
package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.dto.ProfileDTO;
import com.example.ecommerce_be.dto.UpdateStaffRoleRequest;
import com.example.ecommerce_be.dto.StaffDTO;
import com.example.ecommerce_be.model.Staff;
import com.example.ecommerce_be.model.User;
import com.example.ecommerce_be.service.StaffService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController

@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private StaffService staffService;

    @GetMapping("/")
    public ResponseEntity<List<Staff>> getAllStaffs() {
        return ResponseEntity.ok(staffService.getAllUsers());
    }
    @PostMapping
    public ResponseEntity<Staff> createStaff(HttpSession session,@RequestBody Staff staffDTO) {
        Long adminId = Long.parseLong(session.getAttribute("userId").toString());
        return ResponseEntity.ok(staffService.create(staffDTO,adminId));
    }
    @GetMapping("/{id}")
    public ResponseEntity<Staff> getStaff(@PathVariable Long id) {
        return ResponseEntity.ok(staffService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Staff> updateStaff(@PathVariable Long id, @RequestBody StaffDTO staffDTO) {
        return ResponseEntity.ok(staffService.updateUser(id, staffDTO));
    }
   
    @PutMapping("/profile")
    public ResponseEntity<Staff> updateProfile(HttpServletRequest request, @RequestBody ProfileDTO profileDTO) {
        HttpSession httpSession = request.getSession(false);
        Long userId = (Long) httpSession.getAttribute("userId");

        Staff updatedStaff = staffService.updateProfile(userId, profileDTO);
        return ResponseEntity.ok(updatedStaff);
    }

    @PutMapping("/upload")
    public ResponseEntity<Map> upload(HttpServletRequest request, @RequestPart("file") MultipartFile file) {
        try {
            HttpSession httpSession = request.getSession(false);
            Long id = Long.parseLong(httpSession.getAttribute("userId").toString());
            return staffService.uploadAvatar(id, file);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    @GetMapping("/profile")
    public ResponseEntity<Staff> getProfile(HttpServletRequest request) {
        HttpSession httpSession = request.getSession(false);
        Long userId = (Long) httpSession.getAttribute("userId");

        Staff updatedUser = staffService.getUserById(userId);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/fire/{id}")
    public ResponseEntity<?> fireStaff(HttpServletRequest request,@PathVariable Long id) {
        HttpSession httpSession = request.getSession(false);
        Long adminId = Long.parseLong(httpSession.getAttribute("userId").toString());
        staffService.fireStaff(id,adminId);
        return ResponseEntity.ok().build();
    }
}
