package org.erenaltun.iskolaylastirmauygulamasi.Mapper;

import org.erenaltun.iskolaylastirmauygulamasi.Dto.PersonDto;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.TasinabilirCihazlarDto;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Person;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Zimmet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = {GsmLineMapper.class})
public abstract class PersonMapper {

    @Autowired
    protected DeviceMapper deviceMapper;

    @Mapping(target = "uzerindekiCihazlar", ignore = true)
    @Mapping(target = "gsmHatlari", ignore = true)
    public abstract Person toEntity(PersonDto dto);

    @Mapping(target = "cihazlar", expression = "java(mapZimmetToDeviceDto(person.getUzerindekiCihazlar()))")
    @Mapping(source = "gsmHatlari", target = "gsmHatlari")
    public abstract PersonDto toDto(Person person);

    public abstract List<PersonDto> toDtoList(List<Person> persons);

    protected List<TasinabilirCihazlarDto> mapZimmetToDeviceDto(List<Zimmet> zimmetler) {
        if (zimmetler == null || zimmetler.isEmpty()) return Collections.emptyList();

        return zimmetler.stream()
                .filter(Zimmet::isAktifMi)
                .map(zimmet -> deviceMapper.toDto(zimmet.getDevice()))
                .collect(Collectors.toList());
    }
}