package com.worksphere.worksphere;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import com.worksphere.worksphere.dto.EmployeeDirectoryDTO;

@Component
public class IdentityClientFallbackFactory implements FallbackFactory<IdentityClient> {
    @Override
    public IdentityClient create(Throwable cause) {
        return new IdentityClient() {
            private EmployeeDirectoryDTO unavailable(String key) {
                EmployeeDirectoryDTO response = new EmployeeDirectoryDTO();
                response.setEmpId(key);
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
