package org.example.demo;

/**
 * Пользователь системы: логин, ФИО и роль.
 */
public class User {

    private int userId;
    private String login;
    private String lastName;
    private String firstName;
    private String middleName;
    private String role;

    public User() {
    }

    public User(int userId, String login, String lastName, String firstName,
                String middleName, String role) {
        this.userId = userId;
        this.login = login;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
        this.role = role;
    }

    /** Фамилия Имя Отчество. */
    public String getFullName() {
        StringBuilder name = new StringBuilder(lastName == null ? "" : lastName.trim());
        if (firstName != null && !firstName.isBlank()) {
            name.append(' ').append(firstName.trim());
        }
        if (middleName != null && !middleName.isBlank()) {
            name.append(' ').append(middleName.trim());
        }
        return name.toString().trim();
    }

    public boolean isGuest() {
        return role == null || role.isBlank()
                || role.toLowerCase().contains("гост")
                || role.toLowerCase().contains("guest")
                || role.toLowerCase().contains("неавториз");
    }

    public boolean isAdmin() {
        return role != null && (role.toLowerCase().contains("админ") || role.toLowerCase().contains("admin"));
    }

    public boolean isManager() {
        return role != null && (role.toLowerCase().contains("менеджер") || role.toLowerCase().contains("manager"));
    }

    public boolean isAuthorized() {
        return !isGuest();
    }

    /** Неавторизованный пользователь: только просмотр каталога. */
    public static User guest() {
        return new User(0, "guest", "Гость", "", "", "Гость");
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getRole() {
        return role == null ? "" : role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
