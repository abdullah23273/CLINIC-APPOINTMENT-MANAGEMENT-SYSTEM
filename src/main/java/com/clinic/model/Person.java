package com.clinic.model;

import java.util.Objects;

/**
 * Abstract base class representing a person in the clinic system.
 */
public abstract class Person {

  private String id;
  private String fullName;
  private String phone;
  private String email;

  protected Person() {
  }

  protected Person(String id, String fullName, String phone, String email) {
    this.id = id;
    this.fullName = fullName;
    this.phone = phone;
    this.email = email;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (other == null || getClass() != other.getClass()) {
      return false;
    }
    Person person = (Person) other;
    return Objects.equals(id, person.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
