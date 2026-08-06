package org.erenaltun.iskolaylastirmauygulamasi.service.ınt;

import org.erenaltun.iskolaylastirmauygulamasi.Dto.PersonDto;

import java.util.List;

public interface IPersonService {
    List<PersonDto> getAllPersons();
    PersonDto getPersonByTc(String tcKimlikNo);

    PersonDto createPerson(PersonDto dto);        // yeni
    PersonDto updatePerson(Long id, PersonDto dto); // yeni
    void deletePerson(Long id);
    List<PersonDto> searchPersons(String arama);

}
