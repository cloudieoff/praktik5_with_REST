package ru.kafis.praktik.dto.rest;

import ru.kafis.praktik.entity.Applicant.Gender;
import java.time.LocalDate;
import java.util.List;

public class ApplicantResponse {

    private Long id;
    private String lastName;
    private String firstName;
    private String middleName;
    private Gender gender;
    private String nationality;
    private LocalDate birthDate;

    // Адрес
    private AddressResponse address;

    // Оценки
    private List<ExamScoreResponse> examScores;

    private Double passingScore;

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public AddressResponse getAddress() { return address; }
    public void setAddress(AddressResponse address) { this.address = address; }

    public List<ExamScoreResponse> getExamScores() { return examScores; }
    public void setExamScores(List<ExamScoreResponse> examScores) { this.examScores = examScores; }

    public Double getPassingScore() { return passingScore; }
    public void setPassingScore(Double passingScore) { this.passingScore = passingScore; }

    // Вложенные DTO
    public static class AddressResponse {
        private String postalCode;
        private String country;
        private String region;
        private String district;
        private String city;
        private String street;
        private String house;
        private String apartment;

        // геттеры и сеттеры
        public String getPostalCode() { return postalCode; }
        public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        public String getRegion() { return region; }
        public void setRegion(String region) { this.region = region; }
        public String getDistrict() { return district; }
        public void setDistrict(String district) { this.district = district; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
        public String getHouse() { return house; }
        public void setHouse(String house) { this.house = house; }
        public String getApartment() { return apartment; }
        public void setApartment(String apartment) { this.apartment = apartment; }
    }

    public static class ExamScoreResponse {
        private String subject;
        private Integer score;

        // геттеры и сеттеры
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }
    }
}