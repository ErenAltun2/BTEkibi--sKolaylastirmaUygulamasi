package org.erenaltun.iskolaylastirmauygulamasi.controller;

import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GenericResponse;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.PersonDto;
import org.erenaltun.iskolaylastirmauygulamasi.service.ınt.IPersonService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personel")
@RequiredArgsConstructor
public class PersonController {

    private final IPersonService personService;

    @GetMapping
    public GenericResponse<List<PersonDto>> getAllPersons() {
        return GenericResponse.<List<PersonDto>>builder()
                .success(true)
                .message("Tüm personeller başarıyla listelendi.")
                .data(personService.getAllPersons())
                .build();
    }

    @GetMapping("/tc/{tcKimlikNo}")
    public GenericResponse<PersonDto> getPersonByTc(@PathVariable String tcKimlikNo) {
        return GenericResponse.<PersonDto>builder()
                .success(true)
                .message("Personel detayları başarıyla getirildi.")
                .data(personService.getPersonByTc(tcKimlikNo))
                .build();
    }

    @PostMapping
    public GenericResponse<PersonDto> createPerson(@RequestBody PersonDto dto) {
        return GenericResponse.<PersonDto>builder()
                .success(true)
                .message("Personel başarıyla eklendi.")
                .data(personService.createPerson(dto))
                .build();
    }

    @PutMapping("/{id}")
    public GenericResponse<PersonDto> updatePerson(
            @PathVariable Long id,
            @RequestBody PersonDto dto) {
        return GenericResponse.<PersonDto>builder()
                .success(true)
                .message("Personel başarıyla güncellendi.")
                .data(personService.updatePerson(id, dto))
                .build();
    }

    @DeleteMapping("/{id}")
    public GenericResponse<Void> deletePerson(@PathVariable Long id) {
        personService.deletePerson(id);
        return GenericResponse.<Void>builder()
                .success(true)
                .message("Personel başarıyla silindi.")
                .data(null)
                .build();
    }

    @GetMapping("/ara")
    public GenericResponse<List<PersonDto>> searchPersons(@RequestParam String q) {
        return GenericResponse.<List<PersonDto>>builder()
                .success(true)
                .message("Arama sonuçları getirildi.")
                .data(personService.searchPersons(q))
                .build();
    }

}