package ru.kafis.praktik.controller.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.kafis.praktik.dto.ExamScoreDto;
import ru.kafis.praktik.dto.rest.ApplicantRequest;
import ru.kafis.praktik.dto.rest.ApplicantResponse;
import ru.kafis.praktik.entity.Address;
import ru.kafis.praktik.entity.Applicant;
import ru.kafis.praktik.entity.ExamScore;
import ru.kafis.praktik.service.ApplicantService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/applicants")
@Tag(name = "Абитуриенты", description = "Управление абитуриентами")
public class ApplicantRestController {

    @Autowired
    private ApplicantService applicantService;

    // Вспомогательный метод для преобразования Applicant -> ApplicantResponse
    private ApplicantResponse toResponse(Applicant applicant) {
        ApplicantResponse response = new ApplicantResponse();
        response.setId(applicant.getId());
        response.setLastName(applicant.getLastName());
        response.setFirstName(applicant.getFirstName());
        response.setMiddleName(applicant.getMiddleName());
        response.setGender(applicant.getGender());
        response.setNationality(applicant.getNationality());
        response.setBirthDate(applicant.getBirthDate());
        response.setPassingScore(applicant.getPassingScore());

        // Адрес
        if (applicant.getAddress() != null) {
            ApplicantResponse.AddressResponse addressResponse = new ApplicantResponse.AddressResponse();
            addressResponse.setPostalCode(applicant.getAddress().getPostalCode());
            addressResponse.setCountry(applicant.getAddress().getCountry());
            addressResponse.setRegion(applicant.getAddress().getRegion());
            addressResponse.setDistrict(applicant.getAddress().getDistrict());
            addressResponse.setCity(applicant.getAddress().getCity());
            addressResponse.setStreet(applicant.getAddress().getStreet());
            addressResponse.setHouse(applicant.getAddress().getHouse());
            addressResponse.setApartment(applicant.getAddress().getApartment());
            response.setAddress(addressResponse);
        }

        // Оценки
        if (applicant.getExamScores() != null) {
            List<ApplicantResponse.ExamScoreResponse> examResponses = applicant.getExamScores().stream()
                    .map(es -> {
                        ApplicantResponse.ExamScoreResponse er = new ApplicantResponse.ExamScoreResponse();
                        er.setSubject(es.getSubject());
                        er.setScore(es.getScore());
                        return er;
                    })
                    .collect(Collectors.toList());
            response.setExamScores(examResponses);
        }

        return response;
    }

    @Operation(summary = "Получить список всех абитуриентов")
    @GetMapping
    public List<ApplicantResponse> list() {
        return applicantService.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Получить абитуриента по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Найден"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApplicantResponse> getById(@PathVariable Long id) {
        return applicantService.findById(id)
                .map(applicant -> ResponseEntity.ok(toResponse(applicant)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Создать нового абитуриента")
    @ApiResponse(responseCode = "201", description = "Создан")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicantResponse create(@Valid @RequestBody ApplicantRequest request) {
        Applicant created = applicantService.createFromRequest(request);
        return toResponse(created);
    }

    @Operation(summary = "Обновить абитуриента")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Обновлён"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApplicantResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody ApplicantRequest request) {
        if (!applicantService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Applicant updated = applicantService.updateFromRequest(id, request);
        return ResponseEntity.ok(toResponse(updated));
    }

    @Operation(summary = "Удалить абитуриента")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Удалён"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!applicantService.existsById(id)) {
            throw new IllegalArgumentException("Абитуриент не найден");
        }
        applicantService.delete(id);
    }

    // === Расширенная бизнес-логика ===

    @Operation(summary = "Поиск абитуриентов по фильтрам")
    @GetMapping("/search")
    public List<ApplicantResponse> search(
            @Parameter(description = "Фамилия (часть)") @RequestParam(required = false) String lastName,
            @Parameter(description = "Минимальный проходной балл") @RequestParam(required = false) Double minPassingScore,
            @Parameter(description = "Название предмета (точное совпадение)") @RequestParam(required = false) String subject) {
        return applicantService.search(lastName, minPassingScore, subject).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Получить статистику по абитуриентам")
    @GetMapping("/stats")
    public StatisticsResponse getStatistics() {
        List<Applicant> all = applicantService.findAll();
        long total = all.size();
        long male = all.stream().filter(a -> a.getGender() == Applicant.Gender.MALE).count();
        long female = all.stream().filter(a -> a.getGender() == Applicant.Gender.FEMALE).count();
        double avgPassingScore = all.stream()
                .filter(a -> a.getPassingScore() != null)
                .mapToDouble(Applicant::getPassingScore)
                .average()
                .orElse(0.0);

        // Самая популярная дисциплина (по количеству сдавших)
        String topSubject = all.stream()
                .flatMap(a -> a.getExamScores().stream())
                .collect(Collectors.groupingBy(ExamScore::getSubject, Collectors.counting()))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("Нет данных");

        StatisticsResponse stats = new StatisticsResponse();
        stats.setTotal(total);
        stats.setMale(male);
        stats.setFemale(female);
        stats.setAveragePassingScore(avgPassingScore);
        stats.setTopSubject(topSubject);
        return stats;
    }

    // Вложенный класс для статистики
    public static class StatisticsResponse {
        private long total;
        private long male;
        private long female;
        private double averagePassingScore;
        private String topSubject;

        // геттеры и сеттеры
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public long getMale() { return male; }
        public void setMale(long male) { this.male = male; }
        public long getFemale() { return female; }
        public void setFemale(long female) { this.female = female; }
        public double getAveragePassingScore() { return averagePassingScore; }
        public void setAveragePassingScore(double averagePassingScore) { this.averagePassingScore = averagePassingScore; }
        public String getTopSubject() { return topSubject; }
        public void setTopSubject(String topSubject) { this.topSubject = topSubject; }
    }
}