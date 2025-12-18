package com.example.travelmap.config;

import com.example.travelmap.entity.TravelRecord;
import com.example.travelmap.entity.User;
import com.example.travelmap.repository.TravelRecordRepository;
import com.example.travelmap.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TravelRecordRepository travelRecordRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           TravelRecordRepository travelRecordRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.travelRecordRepository = travelRecordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // 检查是否已有测试用户 - 使用 Optional 的 isPresent() 方法
        Optional<User> existingUser = userRepository.findByUsername("testuser");
        if (!existingUser.isPresent()) {
            // 创建测试用户
            User user = new User();
            user.setUsername("testuser");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setEmail("test@example.com");
            User savedUser = userRepository.save(user);

            // 创建测试旅行记录
            TravelRecord record1 = new TravelRecord();
            record1.setUser(savedUser);
            record1.setTitle("故宫之旅");
            record1.setLocationName("故宫");
            record1.setDescription("明清两代的皇家宫殿");
            record1.setReflection("第一次看到这么宏伟的古建筑，感受到了中华文明的博大精深");
            record1.setLatitude(39.916344);
            record1.setLongitude(116.397155);
            record1.setVisitDate(LocalDate.of(2024, 1, 15));
            record1.setAddress("北京市东城区景山前街4号");
            travelRecordRepository.save(record1);

            TravelRecord record2 = new TravelRecord();
            record2.setUser(savedUser);
            record2.setTitle("外滩夜景");
            record2.setLocationName("外滩");
            record2.setDescription("上海标志性景观");
            record2.setReflection("夜晚的外滩真的太美了！灯光璀璨，现代建筑与历史建筑交相辉映");
            record2.setLatitude(31.239677);
            record2.setLongitude(121.499817);
            record2.setVisitDate(LocalDate.of(2024, 2, 20));
            record2.setAddress("上海市黄浦区中山东一路");
            travelRecordRepository.save(record2);

            System.out.println("测试数据创建完成！");
            System.out.println("用户名: testuser, 密码: 123456");
        }
    }
}