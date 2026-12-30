package edu.hrbeu.redresources.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
    USER("USER", "普通师生"),
    ADMIN("ADMIN", "管理员"),
    SUPER_ADMIN("SUPER_ADMIN", "超级管理员");

    private final String code;
    private final String label;

    public static boolean isValid(String role) {
        if (role == null) {
            return false;
        }
        return USER.code.equals(role) || ADMIN.code.equals(role) || SUPER_ADMIN.code.equals(role);
    }

    public static boolean isAdmin(String role) {
        return ADMIN.code.equals(role) || SUPER_ADMIN.code.equals(role);
    }
}
