package com.examplatform.dto.response;

public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private long expiresIn;
    private UserDetailsDto user;

    public LoginResponse() {}

    public LoginResponse(String token, long expiresIn, UserDetailsDto user) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(long expiresIn) { this.expiresIn = expiresIn; }

    public UserDetailsDto getUser() { return user; }
    public void setUser(UserDetailsDto user) { this.user = user; }

    public static class UserDetailsDto {
        private Long id;
        private String name;
        private String email;
        private String role;
        private boolean mustChangePassword;
        private boolean canEditProfile;
        private String dept;
        private String subject;

        public UserDetailsDto() {}

        public UserDetailsDto(Long id, String name, String email, String role, boolean mustChangePassword) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.mustChangePassword = mustChangePassword;
            this.canEditProfile = false;
            this.dept = "Computer Science"; // Default mocking matching requirements
            this.subject = "Data Structures";
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public boolean isMustChangePassword() { return mustChangePassword; }
        public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }

        public boolean isCanEditProfile() { return canEditProfile; }
        public void setCanEditProfile(boolean canEditProfile) { this.canEditProfile = canEditProfile; }

        public String getDept() { return dept; }
        public void setDept(String dept) { this.dept = dept; }

        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
    }
}