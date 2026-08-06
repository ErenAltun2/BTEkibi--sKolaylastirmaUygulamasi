package org.erenaltun.iskolaylastirmauygulamasi.service;

import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.PersonDto;
import org.erenaltun.iskolaylastirmauygulamasi.Mapper.PersonMapper;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Person;
import org.erenaltun.iskolaylastirmauygulamasi.repository.PersonRepository;
import org.erenaltun.iskolaylastirmauygulamasi.service.ınt.IPersonService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonService implements IPersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    @Override
    public List<PersonDto> getAllPersons() {
        List<Person> persons = personRepository.findAll();
        return personMapper.toDtoList(persons);
    }

    @Override
    public PersonDto getPersonByTc(String tcKimlikNo) {
        Person person = personRepository.findByTcKimlikNo(tcKimlikNo)
                .orElseThrow(() -> new RuntimeException("Bu TC Kimlik Numarasına ait personel bulunamadı: " + tcKimlikNo));

        return personMapper.toDto(person);
    }

    @Override
    public PersonDto createPerson(PersonDto dto) {
        Person person = personMapper.toEntity(dto);
        Person saved = personRepository.save(person);
        return personMapper.toDto(saved);
    }

    @Override
    public PersonDto updatePerson(Long id, PersonDto dto) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personel bulunamadı: " + id));
        person.setAd(dto.getAd());
        person.setSoyad(dto.getSoyad());
        person.setEposta(dto.getEposta());
        person.setTcKimlikNo(dto.getTcKimlikNo());
        person.setGsmNo(dto.getGsmNo());
        person.setLokasyon(dto.getLokasyon());
        person.setKullaniciAdi(dto.getKullaniciAdi());
        person.setUnvan(dto.getUnvan());
        return personMapper.toDto(personRepository.save(person));
    }

    @Override
    public void deletePerson(Long id) {
        personRepository.deleteById(id);
    }
    @Override
    public List<PersonDto> searchPersons(String arama) {
        return personMapper.toDtoList(
                personRepository.searchByAdSoyad(arama)
        );
    }
}