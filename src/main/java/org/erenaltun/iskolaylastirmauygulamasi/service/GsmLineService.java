package org.erenaltun.iskolaylastirmauygulamasi.service;

import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GenericResponse;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GsmLineDto;
import org.erenaltun.iskolaylastirmauygulamasi.Mapper.DeviceMapper;
import org.erenaltun.iskolaylastirmauygulamasi.Mapper.GsmLineMapper;
import org.erenaltun.iskolaylastirmauygulamasi.entity.GsmLine;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Person;
import org.erenaltun.iskolaylastirmauygulamasi.repository.GsmLineRepository;
import org.erenaltun.iskolaylastirmauygulamasi.repository.PersonRepository;
import org.erenaltun.iskolaylastirmauygulamasi.service.ınt.IGsmLineService;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GsmLineService implements IGsmLineService {
    private final GsmLineRepository gsmLineRepository;
    private final GsmLineMapper gsmLineMapper;
    private final PersonRepository personRepository;

    @Override
    public List<GsmLineDto> AllGsmLines() {
        List<GsmLine> gsm = gsmLineRepository.findAll();
        return gsmLineMapper.toDtoList(gsm);
    }

    @Override
    public GsmLineDto findGsm(String number) {
        GsmLine gsm = gsmLineRepository.findByNumara(number);
        return gsm != null ? gsmLineMapper.toDto(gsm) : null;
    }

    @Override
    public GsmLineDto insertGsm(GsmLineDto dto) {
        // Numara kontrolü
        GsmLine existing = gsmLineRepository.findByNumara(dto.getHatNumarasi());
        if (existing != null) {
            throw new RuntimeException("Bu numara sistemde zaten kayıtlı!");
        }

        GsmLine gsmLine = gsmLineMapper.toEntity(dto);

        // PERSONEL ATAMASI (YENİ)
        if (dto.getPersonId() != null) {
            Person p = personRepository.findById(dto.getPersonId())
                    .orElseThrow(() -> new RuntimeException("Personel bulunamadı!"));
            gsmLine.setPerson(p);
        }

        GsmLine saved = gsmLineRepository.save(gsmLine);
        return gsmLineMapper.toDto(saved);
    }

    @Override
    public GsmLineDto updateGsm(Long id, GsmLineDto dto) {
        GsmLine existing = gsmLineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Güncellenecek hat bulunamadı!"));

        // Entity'yi DTO'dan gelen bilgilerle güncelle
        existing.setNumara(dto.getHatNumarasi());
        existing.setOperator(dto.getOperator());
        existing.setTarife(dto.getTarife());
        existing.setOnay(dto.getOnay());
        existing.setDonanimTipi(dto.getDonanimTipi());

        // PERSONEL ATAMASI (YENİ)
        if (dto.getPersonId() != null) {
            Person p = personRepository.findById(dto.getPersonId())
                    .orElseThrow(() -> new RuntimeException("Personel bulunamadı!"));
            existing.setPerson(p);
        } else {
            existing.setPerson(null); // Personel seçilmemişse boşa çıkar (Yedek)
        }

        GsmLine updated = gsmLineRepository.save(existing);
        return gsmLineMapper.toDto(updated);
    }

    @Override
    public void deleteGsm(Long id) {
        if (!gsmLineRepository.existsById(id)) {
            throw new RuntimeException("Silinecek kayıt bulunamadı!");
        }
        gsmLineRepository.deleteById(id);
    }
}
