package com.worksphere.worksphere;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import com.worksphere.worksphere.dto.EmployeeDirectoryDTO;

@Component
public class EmployeeDirectoryFallbackFactory implements FallbackFactory<EmployeeDirectoryClient> {
    @Override
    public EmployeeDirectoryClient create(Throwable cause) {
        return new EmployeeDirectoryClient() {
            private EmployeeDirectoryDTO unavailable(String employeeKey) {
                EmployeeDirectoryDTO response = new EmployeeDirectoryDTO();
                response.setEmpId(employeeKey);
                response.setActive(false);
                response.setAvailable(false);
                return response;
            }

            @Override
            public EmployeeDirectoryDTO getEmployee(String empId) { return unavailable(empId); }

            @Override
            public EmployeeDirectoryDTO getEmployeeByEmail(String email) { return unavailable(email); }
        };
    }
}
