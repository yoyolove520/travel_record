package com.example.travelmap.controller;

import com.example.travelmap.entity.TravelRecord;
import com.example.travelmap.entity.User;
import com.example.travelmap.service.TravelRecordService;
import com.example.travelmap.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 旅行记录控制器
 * 负责处理旅行记录的增删改查操作[citation:1]
 */
@Controller
@RequestMapping("/records")
public class TravelRecordController {

    private final TravelRecordService travelRecordService;
    private final UserService userService;

    public TravelRecordController(TravelRecordService travelRecordService, UserService userService) {
        this.travelRecordService = travelRecordService;
        this.userService = userService;
    }

    /**
     * 显示添加旅行记录表单页面[citation:1]
     * @param model 模型对象
     * @return 表单页面视图名称
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("pageTitle", "添加旅行记录");
        return "record-form";
    }

    /**
     * 保存新的旅行记录
     * @param formData 表单数据
     * @param authentication 用户认证信息
     * @return 操作结果响应
     */
    @PostMapping("/save")
    @ResponseBody
    public ResponseEntity<?> saveRecord(@RequestBody TravelRecordFormData formData,
                                        Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username);

            TravelRecord record = new TravelRecord();
            record.setUser(user);
            record.setTitle(formData.getTitle());
            record.setLocationName(formData.getLocationName());
            record.setDescription(formData.getDescription());
            record.setReflection(formData.getReflection());
            record.setLatitude(formData.getLatitude());
            record.setLongitude(formData.getLongitude());
            record.setVisitDate(formData.getVisitDate());
            record.setAddress(formData.getAddress());

            TravelRecord savedRecord = travelRecordService.saveTravelRecord(record);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "记录保存成功");
            response.put("record", savedRecord);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "保存失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 显示编辑旅行记录表单页面[citation:1]
     * @param id 记录ID
     * @param authentication 用户认证信息
     * @param model 模型对象
     * @return 表单页面视图名称
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Authentication authentication, Model model) {
        try {
            TravelRecord record = travelRecordService.findById(id);
            if (record != null && record.getUser().getUsername().equals(authentication.getName())) {
                model.addAttribute("record", record);
                model.addAttribute("pageTitle", "编辑旅行记录");
                return "record-form";
            }
        } catch (Exception e) {
            // 记录不存在或无权限
            System.err.println("编辑记录错误: " + e.getMessage());
        }
        return "redirect:/map?error=record_not_found";
    }

    /**
     * 更新现有旅行记录
     * @param id 记录ID
     * @param formData 表单数据
     * @param authentication 用户认证信息
     * @return 操作结果响应
     */
    @PostMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<?> updateRecord(@PathVariable Long id,
                                          @RequestBody TravelRecordFormData formData,
                                          Authentication authentication) {
        try {
            TravelRecord existingRecord = travelRecordService.findById(id);
            if (existingRecord == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "记录不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            if (!existingRecord.getUser().getUsername().equals(authentication.getName())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "无权修改此记录");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            // 覆盖式更新所有字段
            existingRecord.setTitle(formData.getTitle());
            existingRecord.setLocationName(formData.getLocationName());
            existingRecord.setDescription(formData.getDescription());
            existingRecord.setReflection(formData.getReflection());
            existingRecord.setLatitude(formData.getLatitude());
            existingRecord.setLongitude(formData.getLongitude());
            existingRecord.setVisitDate(formData.getVisitDate());
            existingRecord.setAddress(formData.getAddress());
            existingRecord.setUpdatedTime(LocalDateTime.now());

            TravelRecord savedRecord = travelRecordService.saveTravelRecord(existingRecord);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "记录更新成功");
            response.put("record", savedRecord);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 删除旅行记录
     * @param id 记录ID
     * @param authentication 用户认证信息
     * @return 操作结果响应
     */
    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteRecord(@PathVariable Long id, Authentication authentication) {
        try {
            TravelRecord record = travelRecordService.findById(id);
            if (record != null && record.getUser().getUsername().equals(authentication.getName())) {
                travelRecordService.deleteTravelRecord(id);

                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "记录删除成功");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "记录不存在或无权限");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 获取当前用户的所有旅行记录(API接口)[citation:1]
     * @param authentication 用户认证信息
     * @return 旅行记录列表
     */
    @GetMapping("/api/user-records")
    @ResponseBody
    public ResponseEntity<?> getUserRecords(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username);
            List<TravelRecord> records = travelRecordService.getUserTravelRecords(user);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("records", records);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 旅行记录表单数据接收类
     * 用于接收前端提交的旅行记录数据
     */
    public static class TravelRecordFormData {
        private String title;
        private String locationName;
        private String description;
        private String reflection;
        private Double latitude;
        private Double longitude;
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private LocalDate visitDate;
        private String address;

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getLocationName() { return locationName; }
        public void setLocationName(String locationName) { this.locationName = locationName; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getReflection() { return reflection; }
        public void setReflection(String reflection) { this.reflection = reflection; }

        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }

        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }

        public LocalDate getVisitDate() { return visitDate; }
        public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
    }
}