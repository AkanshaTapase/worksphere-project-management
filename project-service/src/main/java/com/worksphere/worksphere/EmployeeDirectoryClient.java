package com.worksphere.worksphere;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.worksphere.worksphere.dto.EmployeeDirectoryDTO;

@FeignClient(name = "identity-service", configuration = FeignBearerTokenConfiguration.class,
        fallbackFactory = EmployeeDirectoryFallbackFactory.class)
public interface EmployeeDirectoryClient {
    @GetMapping("/internal/employees/{empId}")
    EmployeeDirectoryDTO getEmployee(@PathVariable("empId") String empId);

    @GetMapping("/internal/employees/by-email/{email}")
    EmployeeDirectoryDTO getEmployeeByEmail(@PathVariable("email") String email);
}
