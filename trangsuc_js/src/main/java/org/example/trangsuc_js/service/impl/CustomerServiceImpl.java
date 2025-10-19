package org.example.trangsuc_js.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.trangsuc_js.dto.customer.*;
import org.example.trangsuc_js.entity.CustomerAddress;
import org.example.trangsuc_js.entity.User;
import org.example.trangsuc_js.repository.CustomerAddressRepository;
import org.example.trangsuc_js.exception.BadRequestException;
import org.example.trangsuc_js.repository.UserRepository;
import org.example.trangsuc_js.service.CustomerService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    
    private final UserRepository userRepo;
    private final CustomerAddressRepository addressRepo;
    private final PasswordEncoder passwordEncoder;
    private final org.example.trangsuc_js.repository.OrderRepository orderRepo;
    
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    @Override
    @Transactional(readOnly = true)
    public CustomerProfileDto getProfile() {
        User user = getCurrentUser();
        return toCustomerProfileDto(user);
    }
    
    @Override
    @Transactional
    public CustomerProfileDto updateProfile(UpdateProfileDto dto) {
        User user = getCurrentUser();

        // Nếu cả payload và dữ liệu hiện tại đều không có email => báo lỗi 400
        if ((dto.getEmail() == null || dto.getEmail().trim().isEmpty())
                && (user.getEmail() == null || user.getEmail().trim().isEmpty())) {
            throw new BadRequestException("Email không được để trống");
        }

        // Full name
        if (dto.getFullName() != null) {
            user.setFullName(dto.getFullName());
        }

        // Email: chỉ cập nhật khi có giá trị và khác hiện tại; không cho phép null
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            String newEmail = dto.getEmail().trim();
            if (!newEmail.equalsIgnoreCase(user.getEmail()) && userRepo.existsByEmail(newEmail)) {
                throw new BadRequestException("Email đã được sử dụng bởi tài khoản khác");
            }
            user.setEmail(newEmail);
        }

        // Phone number
        if (dto.getPhoneNumber() != null) {
            user.setPhoneNumber(dto.getPhoneNumber());
        }

        // Date of birth
        if (dto.getDateOfBirth() != null && !dto.getDateOfBirth().isEmpty()) {
            try {
                java.time.LocalDate localDate = java.time.LocalDate.parse(dto.getDateOfBirth());
                user.setDateOfBirth(localDate.atStartOfDay());
            } catch (Exception e) {
                throw new BadRequestException("Định dạng ngày sinh không hợp lệ. Vui lòng dùng yyyy-MM-dd");
            }
        }

        // Gender
        if (dto.getGender() != null && !dto.getGender().isEmpty()) {
            try {
                user.setGender(User.Gender.valueOf(dto.getGender().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Giới tính không hợp lệ. Chấp nhận: MALE, FEMALE, OTHER");
            }
        }

        // Address fields (cho phép null để xoá giá trị nếu client gửi null)
        if (dto.getAddress() != null) {
            user.setAddress(dto.getAddress());
        }
        if (dto.getCity() != null) {
            user.setCity(dto.getCity());
        }
        if (dto.getProvince() != null) {
            user.setProvince(dto.getProvince());
        }
        if (dto.getPostalCode() != null) {
            user.setPostalCode(dto.getPostalCode());
        }
        if (dto.getCountry() != null) {
            user.setCountry(dto.getCountry());
        }
        if (dto.getPreferredLanguage() != null) {
            user.setPreferredLanguage(dto.getPreferredLanguage());
        }
        if (dto.getPreferredCurrency() != null) {
            user.setPreferredCurrency(dto.getPreferredCurrency());
        }

        // Ensure email is never null/blank before save
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            String principalEmail = SecurityContextHolder.getContext().getAuthentication() != null
                    ? SecurityContextHolder.getContext().getAuthentication().getName()
                    : null;
            if (principalEmail != null && !principalEmail.trim().isEmpty()) {
                user.setEmail(principalEmail.trim());
            } else {
                throw new BadRequestException("Email không được để trống");
            }
        }

        user.setUpdatedAt(LocalDateTime.now());

        try {
            userRepo.save(user);
        } catch (DataIntegrityViolationException e) {
            // Chuyển lỗi ràng buộc CSDL thành 400 rõ ràng
            throw new BadRequestException("Dữ liệu không hợp lệ hoặc vi phạm ràng buộc: " + e.getMostSpecificCause().getMessage());
        }
        return toCustomerProfileDto(user);
    }
    
    @Override
    @Transactional
    public void changePassword(ChangePasswordDto dto) {
        User user = getCurrentUser();
        
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Mật khẩu hiện tại không đúng");
        }
        
        // Cho phép frontend gửi thiếu confirmPassword: nếu không có thì bỏ qua việc so khớp
        if (dto.getConfirmPassword() != null && !dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BadRequestException("Mật khẩu mới và xác nhận mật khẩu không khớp");
        }
        
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepo.save(user);
    }
    
    @Override
    @Transactional
    public String uploadAvatar(MultipartFile file) {
        User user = getCurrentUser();
        
        try {
            // For now, simulate file upload by creating a URL
            // In production, you would save the file to storage (AWS S3, local filesystem, etc.)
            String fileName = file.getOriginalFilename();
            String avatarUrl = "/uploads/avatars/" + user.getId() + "/" + fileName;
            
            user.setAvatarUrl(avatarUrl);
            user.setUpdatedAt(LocalDateTime.now());
            userRepo.save(user);
            
            return avatarUrl;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload avatar: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AddressDto> getAddresses() {
        User user = getCurrentUser();
        return addressRepo.findByUser(user).stream()
                .map(this::toAddressDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public AddressDto addAddress(AddressDto dto) {
        User user = getCurrentUser();
        
        CustomerAddress address = new CustomerAddress();
        address.setUser(user);
        address.setType(CustomerAddress.AddressType.valueOf(dto.getType().name()));
        address.setFullName(dto.getFullName());
        address.setPhone(dto.getPhone());
        address.setAddress(dto.getAddress());
        address.setCity(dto.getCity());
        address.setProvince(dto.getProvince());
        address.setPostalCode(dto.getPostalCode());
        address.setIsDefault(dto.getIsDefault());
        
        // If this is set as default, unset other default addresses
        if (dto.getIsDefault()) {
            addressRepo.findByUserIdAndIsDefaultTrue(user.getId())
                    .ifPresent(addr -> {
                        addr.setIsDefault(false);
                        addressRepo.save(addr);
                    });
        }
        
        addressRepo.save(address);
        return toAddressDto(address);
    }
    
    @Override
    @Transactional
    public AddressDto updateAddress(Long id, AddressDto dto) {
        User user = getCurrentUser();
        CustomerAddress address = addressRepo.findByUserIdAndId(user.getId(), id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        
        address.setType(CustomerAddress.AddressType.valueOf(dto.getType().name()));
        address.setFullName(dto.getFullName());
        address.setPhone(dto.getPhone());
        address.setAddress(dto.getAddress());
        address.setCity(dto.getCity());
        address.setProvince(dto.getProvince());
        address.setPostalCode(dto.getPostalCode());
        address.setIsDefault(dto.getIsDefault());
        address.setUpdatedAt(LocalDateTime.now());
        
        // If this is set as default, unset other default addresses
        if (dto.getIsDefault()) {
            addressRepo.findByUserIdAndIsDefaultTrue(user.getId())
                    .ifPresent(addr -> {
                        if (!addr.getId().equals(id)) {
                            addr.setIsDefault(false);
                            addressRepo.save(addr);
                        }
                    });
        }
        
        addressRepo.save(address);
        return toAddressDto(address);
    }
    
    @Override
    @Transactional
    public void deleteAddress(Long id) {
        User user = getCurrentUser();
        CustomerAddress address = addressRepo.findByUserIdAndId(user.getId(), id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        
        addressRepo.delete(address);
    }
    
    @Override
    @Transactional
    public AddressDto setDefaultAddress(Long id) {
        User user = getCurrentUser();
        CustomerAddress address = addressRepo.findByUserIdAndId(user.getId(), id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        
        // Unset current default
        addressRepo.findByUserIdAndIsDefaultTrue(user.getId())
                .ifPresent(addr -> {
                    addr.setIsDefault(false);
                    addressRepo.save(addr);
                });
        
        // Set new default
        address.setIsDefault(true);
        address.setUpdatedAt(LocalDateTime.now());
        addressRepo.save(address);
        
        return toAddressDto(address);
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserStatsDto getUserStats() {
        User user = getCurrentUser();
        long totalOrders = orderRepo.countByUserId(user.getId());
        BigDecimal totalSpent = orderRepo.sumTotalAmountByUserId(user.getId());
        UserStatsDto dto = new UserStatsDto();
        dto.setTotalOrders(totalOrders);
        dto.setTotalSpent(totalSpent != null ? totalSpent : BigDecimal.ZERO);
        dto.setMemberSince(user.getCreatedAt() != null ? user.getCreatedAt().toLocalDate().toString() : null);
        dto.setLastLogin(user.getLastLoginAt() != null ? user.getLastLoginAt().toLocalDate().toString() : null);
        return dto;
    }
    private CustomerProfileDto toCustomerProfileDto(User user) {
        CustomerProfileDto dto = new CustomerProfileDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setDateOfBirth(user.getDateOfBirth());
        dto.setGender(user.getGender() != null ? user.getGender().name() : null);
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setAddress(user.getAddress());
        dto.setCity(user.getCity());
        dto.setProvince(user.getProvince());
        dto.setPostalCode(user.getPostalCode());
        dto.setCountry(user.getCountry());
        dto.setPreferredLanguage(user.getPreferredLanguage());
        dto.setPreferredCurrency(user.getPreferredCurrency());
        dto.setEmailVerified(user.getEmailVerified());
        dto.setPhoneVerified(user.getPhoneVerified());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setLastLoginAt(user.getLastLoginAt());
        return dto;
    }
    
    private AddressDto toAddressDto(CustomerAddress address) {
        AddressDto dto = new AddressDto();
        dto.setId(address.getId());
        dto.setType(AddressDto.AddressType.valueOf(address.getType().name()));
        dto.setFullName(address.getFullName());
        dto.setPhone(address.getPhone());
        dto.setAddress(address.getAddress());
        dto.setCity(address.getCity());
        dto.setProvince(address.getProvince());
        dto.setPostalCode(address.getPostalCode());
        dto.setIsDefault(address.getIsDefault());
        return dto;
    }
}
