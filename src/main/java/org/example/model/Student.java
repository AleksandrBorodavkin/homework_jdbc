package org.example.model;

/**
 * Represents a student record.
 * This is an immutable data carrier class.
 *
 * @param id      the unique identifier of the student
 * @param name    the first name of the student
 * @param surname the last name of the student
 * @param age     the age of the student
 * @param phone   the phone number of the student (can be null)
 * @param email   the email address of the student (unique)
 */
public record Student(
    int id,
    String name,
    String surname,
    int age,
    String phone,
    String email
) {
    /**
     * A compact constructor to create a new Student instance without an ID,
     * typically used before saving to the database where the ID is auto-generated.
     */
    public Student(String name, String surname, int age, String phone, String email) {
        this(0, name, surname, age, phone, email); // Calls the canonical constructor with a default ID
    }
}
