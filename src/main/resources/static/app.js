const API = 'http://localhost:9999/api';

let allCihazlar = [];
let allPersonel = [];
let allGsmHatlar = [];
let currentTipFilter = 'TUMU';
let currentGsmFilter = 'TUMU';
let currentPersonelId = null;
let cihazModalOrijinalPersonId = null; // Cihaz modalı açıldığındaki mevcut zimmetli kişi (varsa) - saveCihaz'da karşılaştırma için
let currentPersonelTc = null;
let _sistemDepo = [];
let _sistemAktif = [];
let allUpdateDrafts = []; // Güncellemeler sekmesi: {id, personId, personName, personEmail, type:'VERILDI'|'IADE', items:[], createdAt, sent}
let _updateDraftCounter = 0;

// ==========================================
// 1. SAYFA YÖNETİMİ
// ==========================================
function showPage(id) {
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));

    const targetPage = document.getElementById('page-' + id);
    if (targetPage) targetPage.classList.add('active');
    if (event && event.currentTarget) event.currentTarget.classList.add('active');

    const titles = {
        welcome: 'Hoşgeldiniz',
        cihazlar: 'Taşınabilir Cihazlar',
        personel: 'Personel Bilgileri',
        sistem: 'Sistem Odasına Ait',
        gsm: 'GSM & Data Hatları',
        excel: 'Excel Yükle',
        guncellemeler: 'Güncellemeler'
    };
    document.getElementById('page-title').textContent = titles[id] || '';

    // Sayfa yüklendiğinde ilgili veriyi tazele
    if (id === 'cihazlar') loadCihazlar();
    else if (id === 'personel') loadPersonel();
    else if (id === 'sistem') loadSistemOdasi();
    else if (id === 'gsm') loadGsmLines();
    else if (id === 'welcome') loadStats();
    else if (id === 'guncellemeler') renderGuncellemeler();
}


async function loadGsmLines() {
    const tbody = document.getElementById('gsm-tbody');
    tbody.innerHTML = '<tr><td colspan="7"><div class="loading"><div class="loading-spinner"></div><br>Yükleniyor...</div></td></tr>';

    try {
        const timestamp = new Date().getTime();
        const r = await fetch(`${API}/gsm?t=${timestamp}`).then(res => res.json());
        allGsmHatlar = r.data || [];
        renderGsmTable();
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="7"><div class="empty-state">⚡ Veriler yüklenemedi.</div></td></tr>';
    }
}

function renderGsmTable() {
    const tbody = document.getElementById('gsm-tbody');
    let data = allGsmHatlar;

    // Tip filtresi (GSM/DATA/TÜMÜ)
    if (currentGsmFilter !== 'TUMU') {
        data = data.filter(g => (g.donanimTipi || '').toUpperCase() === currentGsmFilter);
    }

    // YENİ: arama filtresi
    const gsmSearch = (document.getElementById('gsm-search')?.value || '').toLowerCase().trim();
    if (gsmSearch) {
        data = data.filter(g =>
            (g.hatNumarasi || '').toLowerCase().includes(gsmSearch) ||
            (g.operator || '').toLowerCase().includes(gsmSearch) ||
            (g.tarife || '').toLowerCase().includes(gsmSearch) ||
            (g.personAdSoyad || '').toLowerCase().includes(gsmSearch)
        );
    }

    if (data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7"><div class="empty-state">📭 Kayıt bulunamadı.</div></td></tr>';
        return;
    }

    tbody.innerHTML = data.map(g => {
        let adSoyad = null;
        if (g.personAdSoyad) {
            adSoyad = g.personAdSoyad;
        } else if (g.person && g.person.ad) {
            adSoyad = g.person.ad + ' ' + (g.person.soyad || '');
        }

        const sorumluKisi = adSoyad ? adSoyad : '<span class="badge badge-amber">YEDEK</span>';

        return `
        <tr>
            <td><span class="badge ${g.donanimTipi && g.donanimTipi.includes('DATA') ? 'badge-blue' : 'badge-gray'}">${g.donanimTipi || '-'}</span></td>
            <td><b>${g.hatNumarasi || '-'}</b></td>
            <td>${g.operator || '-'}</td>
            <td>${g.tarife || '-'}</td>
            <td>${sorumluKisi}</td>
            <td><span class="badge badge-gray" style="font-size:10px">${g.onay || 'ONAYLI'}</span></td>
            <td>
                <div style="display: flex; gap: 5px;">
                    <button class="btn btn-sm" onclick="openGsmModal(${g.id})" title="Düzenle">📝</button>
                    <button class="btn btn-sm btn-danger" onclick="deleteGsm(${g.id})" title="Sil">🗑️</button>
                </div>
            </td>
        </tr>`;
    }).join('');
}

async function deleteGsm(id) {
    if (!id) return; // ID yoksa işlem yapma
    if (!confirm('Bu hattı tamamen silmek istediğinize emin misiniz?')) return;

    try {
        const response = await fetch(`${API}/gsm/${id}`, {
            method: 'DELETE'
        });
        const res = await response.json();
        if (res.success) {
            showToast('Kayıt başarıyla silindi.', 'success');
            loadGsmLines();
        }
    } catch (e) { showToast('Silme hatası!', 'error'); }
}
function filterGsm(tip, btn) {
    currentGsmFilter = tip;
    document.querySelectorAll('#page-gsm .tab-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    renderGsmTable();
}

async function openGsmModal(id = null) {
    if (allPersonel.length === 0) await loadPersonel();

    const select = document.getElementById('g-personelSelect');
    select.innerHTML = '<option value="">-- Personel Seçin (YEDEK) --</option>';
    allPersonel.forEach(p => {
        const opt = document.createElement('option');
        opt.value = p.id;
        opt.textContent = `${p.ad} ${p.soyad}`;
        select.appendChild(opt);
    });

    if (id) {
        const g = allGsmHatlar.find(x => x.id === id);
        document.getElementById('g-id').value = g.id;
        document.getElementById('g-numara').value = g.hatNumarasi || '';
        document.getElementById('g-operator').value = g.operator || 'TURKCELL';
        document.getElementById('g-tarife').value = g.tarife || '';

        // KURŞUN GEÇİRMEZ ID KONTROLÜ
        const perId = g.personId || (g.person ? g.person.id : null);
        if(perId) document.getElementById('g-personelSelect').value = perId;
    } else {
        document.getElementById('g-id').value = '';
        document.getElementById('g-numara').value = '';
        document.getElementById('g-personelSelect').value = '';
    }
    openModal('gsm-modal');
}

async function saveGsm() {
    const id = document.getElementById('g-id').value;
    const personId = document.getElementById('g-personelSelect').value; // Seçilen personeli al

    const dto = {
        hatNumarasi: document.getElementById('g-numara').value,
        operator: document.getElementById('g-operator').value,
        tarife: document.getElementById('g-tarife').value,
        donanimTipi: document.getElementById('g-tip').value,
        onay: document.getElementById('g-onay').value,
        personId: personId ? parseInt(personId) : null // Backend'de personId olarak bekliyoruz
    };

    try {
        const url = (id && id !== "") ? `${API}/gsm/${id}` : `${API}/gsm`;
        const method = (id && id !== "") ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(dto)
        });
        const res = await response.json();
        if (res.success) {
            showToast('İşlem başarılı.', 'success');
            closeModal('gsm-modal');

            if (dto.personId) {
                const person = allPersonel.find(p => p.id === dto.personId);
                if (person) {
                    addUpdateDraft(person, 'VERILDI', `GSM Hattı - ${dto.operator || ''} (${dto.hatNumarasi || '—'})`);
                }
            }

            loadGsmLines();
        }
    } catch (e) { showToast('Hata oluştu.', 'error'); }
}

// ==========================================
// 2. DASHBOARD İSTATİSTİKLERİ
// ==========================================
async function loadStats() {
    try {
        const timestamp = new Date().getTime();
        const [cr, pr] = await Promise.all([
            fetch(`${API}/devices?t=${timestamp}`).then(r => r.json()).catch(() => ({ success: false })),
            fetch(`${API}/personel?t=${timestamp}`).then(r => r.json()).catch(() => ({ success: false }))
        ]);
        if (cr.success) allCihazlar = cr.data || [];
        if (pr.success) allPersonel = pr.data || [];

        document.getElementById('stat-cihaz').textContent = allCihazlar.length || '—';
        document.getElementById('stat-personel').textContent = allPersonel.length || '—';

        loadSistemOdasi();
        document.getElementById('api-status').textContent = 'Bağlı';
    } catch (e) {
        document.getElementById('api-status').textContent = 'Bağlantı yok';
    }
}

// ==========================================
// 3. TAŞINABİLİR CİHAZLAR VE DATA HATTI
// ==========================================
async function loadCihazlar() {
    const tbody = document.getElementById('cihaz-tbody');
    tbody.innerHTML = '<tr><td colspan="9"><div class="loading"><div class="loading-spinner"></div><br>Taşınabilir cihazların envanterini yönetin</div></td></tr>';

    try {
        const timestamp = new Date().getTime();
        const r = await fetch(`${API}/devices?t=${timestamp}`).then(res => res.json());

        // DÜZELTME: Kategori alanı boş olanları da 'Taşınabilir' kabul edelim ki eski veriler kaybolmasın
        allCihazlar = (r.data || []).filter(d =>
            !d.kategori ||
            d.kategori === 'TASINABILIR' ||
            d.kategori === ''
        );

        renderCihazlar();
    } catch (e) {
        console.error("Cihaz yükleme hatası:", e);
        tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state">⚡ Veriler yüklenirken bir hata oluştu.</div></td></tr>';
    }
}

function renderCihazlar() {
    const tbody = document.getElementById('cihaz-tbody');
    const search = document.getElementById('cihaz-search').value.toLowerCase();
    let data = allCihazlar;

    if (currentTipFilter !== 'TUMU') {
        data = data.filter(c => (c.donanimTipi || '').toUpperCase().trim() === currentTipFilter);
    }

    if (search) {
        data = data.filter(c =>
            (c.seriNumarasi || '').toLowerCase().includes(search) ||
            (c.markasi || '').toLowerCase().includes(search) ||
            (c.sorumluKisi || '').toLowerCase().includes(search) ||
            (c.donanimTipi || '').toLowerCase().includes(search)
        );
    }

    if (!data.length) {
        tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state">📭 Sonuç bulunamadı</div></td></tr>';
        return;
    }

    tbody.innerHTML = data.map(c => {
        // 1. Önce aktif bir zimmet olup olmadığını kontrol edelim
        // Backend'den gelen 'c' nesnesinin içinde 'zimmetGecmisi' veya 'person' olmalı
        const aktifZimmet = c.zimmetGecmisi ? c.zimmetGecmisi.find(z => z.aktifMi) : null;

        // 2. Personel varsa bilgilerini person nesnesinden çekiyoruz
        const sorumluAd = aktifZimmet && aktifZimmet.person
            ? (aktifZimmet.person.ad + ' ' + aktifZimmet.person.soyad)
            : (c.sorumluKisi || '<span class="badge badge-amber">YEDEK</span>');

        const sorumluUnvan = aktifZimmet && aktifZimmet.person
            ? aktifZimmet.person.unvan
            : (c.sorumluKisiUnvan || '—'); // Eğer eski verilerde unvan varsa onu göster yoksa tire

        return `
    <tr onclick="openCihazModal(${c.id})">
      <td><span class="badge badge-gray">${c.donanimTipi || '—'}</span></td>
      <td><span style="font-weight:500">${c.markasi || '—'}</span>${c.modeli ? `<br><small class="text-muted">${c.modeli}</small>` : ''}</td>
      <td><code>${c.seriNumarasi || '—'}</code></td>
      <td><small>${c.lokasyon || '—'}</small></td>
      <td>${sorumluAd}</td> <td><small>${sorumluUnvan}</small></td>
      <td>${durumBadge(c.durum)}</td>
      <td>${garantiBadge(c.garantiBitisTarihi || c.destekAlinanTedarikci)}</td>
      <td><span class="badge badge-gray" style="font-size:11px;">${c.onay || '—'}</span></td>
      <td onclick="event.stopPropagation()">
        <button class="btn btn-sm" onclick="openCihazModal(${c.id})">Düzenle</button>
      </td>
    </tr>`;
    }).join('');
}

function filterByTip(tip, btn) {
    currentTipFilter = tip;
    document.querySelectorAll('#cihaz-tabs .tab-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    renderCihazlar();
}

function filterCihazTable() { renderCihazlar(); }

// ==========================================
// 4. PERSONEL VE ZİMMET ATAMA
// ==========================================
async function loadPersonel() {
    const grid = document.getElementById('personel-grid');
    grid.innerHTML = '<div style="grid-column:1/-1"><div class="loading"><div class="loading-spinner"></div><br>Yükleniyor...</div></div>';
    try {
        const timestamp = new Date().getTime();
        const r = await fetch(`${API}/personel?t=${timestamp}`);
        const res = await r.json();
        if (!res.success) throw new Error(res.message);
        allPersonel = res.data || [];
        renderPersonelGrid();
    } catch (e) {
        grid.innerHTML = `<div style="grid-column:1/-1"><div class="empty-state">⚡ Bağlantı kurulamadı</div></div>`;
    }
}

function renderPersonelGrid() {
    const grid = document.getElementById('personel-grid');
    const search = document.getElementById('personel-search').value.toLowerCase();

    let data = allPersonel.filter(p =>
        !search ||
        (p.ad || '').toLowerCase().includes(search) ||
        (p.soyad || '').toLowerCase().includes(search) ||
        (p.kullaniciAdi || '').toLowerCase().includes(search)
    );

    if (!data.length) {
        grid.innerHTML = '<div style="grid-column:1/-1"><div class="empty-state">👤 Sonuç bulunamadı</div></div>';
        return;
    }

    grid.innerHTML = data.map(p => {
        const initials = ((p.ad || '?')[0] + (p.soyad || '?')[0]).toUpperCase();
        return `<div class="person-card" onclick="openPersonelModal(${p.id})">
          <div class="person-avatar">${initials}</div>
          <div class="person-name">${p.ad || ''} ${p.soyad || ''}</div>
          <div class="person-username">@${p.kullaniciAdi || '—'}</div>
          <div style="font-size:11px;color:var(--muted)">${p.eposta || '—'}</div>
          ${p.unvan ? `<div style="font-size:11px;color:var(--accent);margin-top:3px">${p.unvan}</div>` : ''}
          <div class="person-meta">
            <span class="badge badge-gray">${p.lokasyon || 'Ankara'}</span>
          </div>
        </div>`;
    }).join('');
}

function filterPersonelGrid() { renderPersonelGrid(); }

async function openPersonelModal(id) {
    const p = allPersonel.find(x => x.id === id);
    if (!p) {
        showToast('Kayıt bulunamadı.', 'error');
        return;
    }

    currentPersonelId = p.id;
    currentPersonelTc = p.tcKimlikNo;
    pendingIadeler = []; // Her modal açılışında bekleyen işlemleri sıfırla
    pendingZimmetler = [];

    document.getElementById('p-id').value = p.id || '';
    document.getElementById('p-adi').value = p.ad || '';
    document.getElementById('p-soyadi').value = p.soyad || '';
    document.getElementById('p-tcKimlikNo').value = p.tcKimlikNo || '';
    document.getElementById('p-gsmNo').value = p.gsmNo || '';
    document.getElementById('p-kullaniciAdi').value = p.kullaniciAdi || '';
    document.getElementById('p-eposta').value = p.eposta || '';
    document.getElementById('p-lokasyon').value = p.lokasyon || '';
    document.getElementById('p-unvan').value = p.unvan || '';

    document.getElementById('personel-delete-btn').style.display = 'inline-flex';
    document.getElementById('zimmet-ata-btn').style.display = 'inline-flex';

    // Cihazları ve GSM Hatlarını arka planda hazırla
    if (allCihazlar.length === 0) await loadCihazlar();
    if (allGsmHatlar.length === 0) await loadGsmLines(); // YENİ EKLENDİ

    loadZimmetler(p);
    openModal('personel-modal');
}

function loadZimmetler(p) {
    const listEl = document.getElementById('zimmet-list');
    listEl.innerHTML = '';
    let html = '';

    const fullName = (p.ad + ' ' + (p.soyad || '')).trim().toLowerCase();

    // 0. BEKLEYEN YENİ ZİMMETLER (henüz "Kaydet"e basılmadı)
    if (pendingZimmetler.length > 0) {
        html += `<div style="font-size:12px; font-weight:bold; color:var(--warning); margin-bottom:10px;">⏳ Eklenecek (Kaydet'e basınca onaylanacak)</div>`;
        html += pendingZimmetler.map(z => {
            const cihaz = allCihazlar.find(c => c.id === z.deviceId);
            if (!cihaz) return '';
            return `
            <div class="zimmet-item" style="opacity:0.75; border-left: 3px solid var(--warning);">
                <div class="zimmet-info">
                    <div class="zimmet-name">${cihaz.donanimTipi || '—'} · ${cihaz.markasi || ''} ${cihaz.modeli || ''}</div>
                    <div class="zimmet-detail">Seri No: ${cihaz.seriNumarasi || '—'} &nbsp;|&nbsp; ${cihaz.lokasyon || '—'}</div>
                </div>
                <div style="display:flex;align-items:center;gap:8px;">
                    <span class="badge badge-amber">Beklemede</span>
                    <button class="btn btn-sm btn-danger" onclick="iptalEtPendingZimmet(${z.deviceId})">Vazgeç</button>
                </div>
            </div>`;
        }).join('');
    }

    // 1. CİHAZLAR BÖLÜMÜ (Mevcut Mantık)
    const kisininCihazlari = allCihazlar.filter(c => {
        if (p.tcKimlikNo && c.tcKimlikNo === p.tcKimlikNo) return true;
        if (c.sorumluKisi && c.sorumluKisi.trim().toLowerCase() === fullName) return true;
        return false;
    });

    if (kisininCihazlari.length > 0) {
        html += `<div style="font-size:12px; font-weight:bold; color:var(--text); margin-bottom:10px;">Donanımlar</div>`;
        html += kisininCihazlari.map(c => {
            const isGsm = String(c.id).startsWith('gsm_');
            const iadeBtn = !isGsm ? `<button class="btn btn-sm btn-danger" onclick="iadeZimmet(${c.id})">İade Al</button>` : '';

            return `
            <div class="zimmet-item">
                <div class="zimmet-info">
                    <div class="zimmet-name">${c.donanimTipi || '—'} · ${c.markasi || ''} ${c.modeli || ''}</div>
                    <div class="zimmet-detail">Seri No: ${c.seriNumarasi || '—'} &nbsp;|&nbsp; ${c.lokasyon || '—'}</div>
                </div>
                <div style="display:flex;align-items:center;gap:8px;">
                    ${garantiBadge(c.destekAlinanTedarikci)}
                    ${iadeBtn}
                </div>
            </div>`;
        }).join('');
    }

    // 2. GSM HATLARI BÖLÜMÜ (Yeni Mantık)
    const kisininHatlari = allGsmHatlar.filter(g => {
        const gid = g.personId || (g.person ? g.person.id : null);
        return gid === p.id;
    });

    if (kisininHatlari.length > 0) {
        html += `<div style="font-size:12px; font-weight:bold; color:var(--text); margin:15px 0 10px 0;">GSM ve Data Hatları</div>`;
// YENİ KOD:
        html += kisininHatlari.map(g => {
            return `
    <div class="zimmet-item" style="border-left: 3px solid var(--accent);">
        <div class="zimmet-info">
            <div class="zimmet-name">📱 ${g.donanimTipi || 'HAT'} · ${g.operator || '—'}</div>
            <div class="zimmet-detail">Numara: <b style="color:var(--text)">${g.hatNumarasi || '—'}</b> &nbsp;|&nbsp; Tarife: ${g.tarife || '—'}</div>
        </div>
        <div style="display:flex;align-items:center;gap:8px;">
            <span class="badge badge-gray">${g.onay || 'ONAYLI'}</span>
            <button class="btn btn-sm" 
                style="background:var(--bg3);border:1px solid var(--border);font-size:11px;" 
                onclick="gsmZimmetKaldir(${g.id})" 
                title="Zimmeti kaldır, hat YEDEK olur">
                📤 Yedek Yap
            </button>
            <button class="btn btn-sm btn-danger" 
                style="font-size:11px;" 
                onclick="gsmSil(${g.id})" 
                title="Hattı sistemden tamamen sil">
                🗑️ Numarayı Sil
            </button>
        </div>
    </div>`;
        }).join('');
    }

    // İkisi de boşsa gösterilecek mesaj
    if (!html) {
        html = '<div style="font-size:12px;color:var(--muted);padding:8px 0">Bu kayda atanmış cihaz veya hat bulunmuyor.</div>';
    }

    listEl.innerHTML = html;
}

async function openZimmetAtaModal() {
    document.getElementById('z-personelId').value = currentPersonelId;
    document.getElementById('z-tarih').value = new Date().toISOString().split('T')[0];
    document.getElementById('z-notlar').value = '';

    if (allCihazlar.length === 0) {
        await loadCihazlar();
    }

    const select = document.getElementById('z-cihazId');
    select.innerHTML = '<option value="">-- Cihaz Seçin --</option>';

    const yalnizCihazlar = allCihazlar.filter(c => !String(c.id).startsWith('gsm_'));
    yalnizCihazlar.forEach(c => {
        const opt = document.createElement('option');
        opt.value = c.id;
        opt.textContent = `${c.donanimTipi} - ${c.markasi} (${c.seriNumarasi})`;
        select.appendChild(opt);
    });

    openModal('zimmet-ata-modal');
}

function zimmetSeriAra(query) {
    const select = document.getElementById('z-cihazId');
    const q = query.toLowerCase().trim();
    select.innerHTML = '<option value="">-- Cihaz Seçin --</option>';

    const yalnizCihazlar = allCihazlar.filter(c => !String(c.id).startsWith('gsm_'));
    const filtered = q ? yalnizCihazlar.filter(c => (c.seriNumarasi || '').toLowerCase().includes(q)) : yalnizCihazlar;

    filtered.forEach(c => {
        const opt = document.createElement('option');
        opt.value = c.id;
        opt.textContent = `${c.donanimTipi} - ${c.markasi} (${c.seriNumarasi})`;
        select.appendChild(opt);
    });
    if (filtered.length === 1) select.value = filtered[0].id;
}

// ZİMMET ATAMA - artık direkt kaydetmiyor, "Kaydet" butonuna basılana kadar bekleyen listeye alıyor
function saveZimmet() {
    const deviceId = parseInt(document.getElementById('z-cihazId').value);
    const notlar = document.getElementById('z-notlar').value;

    if (isNaN(deviceId)) { showToast('Lütfen bir cihaz seçin', 'error'); return; }

    if (pendingZimmetler.some(z => z.deviceId === deviceId)) {
        showToast('Bu cihaz zaten bekleyen zimmet listesinde.', 'error');
        return;
    }
    // Aynı cihaz aynı anda hem iade hem zimmet bekleme listesinde olmasın
    pendingIadeler = pendingIadeler.filter(id => id !== deviceId);

    pendingZimmetler.push({ deviceId, notlar });

    showToast('Zimmet ataması beklemeye alındı. "Kaydet" butonuna basarak onaylayın.', 'success');
    closeModal('zimmet-ata-modal');

    const p = allPersonel.find(x => x.id === currentPersonelId);
    if (p) loadZimmetler(p); // Modal içindeki listeyi "Beklemede" olarak anında güncelle
}

// Bekleyen bir zimmet atamasını (henüz kaydedilmemiş) iptal eder
function iptalEtPendingZimmet(deviceId) {
    pendingZimmetler = pendingZimmetler.filter(z => z.deviceId !== deviceId);
    showToast('Bekleyen zimmet ataması iptal edildi.', 'success');
    const p = allPersonel.find(x => x.id === currentPersonelId);
    if (p) loadZimmetler(p);
}

// Bekleyen zimmet iade listesi (Kaydet'e basılana kadar gerçekleşmez)
let pendingIadeler = [];
let pendingZimmetler = []; // {deviceId, notlar} - "Kaydet"e basılana kadar gerçekleşmeyen bekleyen zimmet atamaları

async function iadeZimmet(cihazId) {
    if (!confirm('Bu zimmeti iade almak istediğinizden emin misiniz?\n\nNot: İşlem, sağ alttaki "Kaydet" butonuna basıldığında gerçekleşecektir.')) return;

    // Bekleyen listeye ekle (çift eklemeyi önle)
    if (!pendingIadeler.includes(cihazId)) {
        pendingIadeler.push(cihazId);
    }

    // Listede görsel olarak "Beklemede" göster
    const p = allPersonel.find(x => x.id === currentPersonelId);
    if (p) {
        // Geçici olarak o cihazı listeden kaldır (görsel geri bildirim)
        const tempCihazlar = allCihazlar.filter(c => !pendingIadeler.includes(c.id) || c.id !== cihazId);
        showToast('İade işlemi beklemeye alındı. Kaydet butonuna basarak onaylayın.', 'success');
        // Zimmet listesini güncelle - sadece bu cihazın butonunu değiştir
        const zimmetItems = document.querySelectorAll('.zimmet-item');
        zimmetItems.forEach(item => {
            const btn = item.querySelector(`[onclick="iadeZimmet(${cihazId})"]`);
            if (btn) {
                btn.textContent = '⏳ Beklemede';
                btn.disabled = true;
                btn.style.opacity = '0.5';
                item.style.opacity = '0.6';
                item.style.borderLeft = '3px solid var(--warning)';
            }
        });
    }
}

// "Kaydet" butonuna basılınca hem bekleyen ZİMMET ATAMALARINI hem de bekleyen İADELERİ gerçekleştirir
async function _executeZimmetIslemleri() {
    const person = allPersonel.find(x => x.id === currentPersonelId);

    // 1. Önce bekleyen yeni zimmet atamalarını gerçekleştir
    for (const z of pendingZimmetler) {
        try {
            const response = await fetch(`${API}/zimmet`, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({ deviceId: z.deviceId, personId: currentPersonelId, notlar: z.notlar })
            });
            const res = await response.json();
            if (response.ok && res.success) {
                const cihaz = allCihazlar.find(c => c.id === z.deviceId);
                if (person && cihaz) {
                    addUpdateDraft(person, 'VERILDI', `${cihaz.donanimTipi || ''} - ${cihaz.markasi || ''} ${cihaz.modeli || ''} (Seri No: ${cihaz.seriNumarasi || '—'})`);
                }
            } else {
                showToast(`Cihaz ${z.deviceId} zimmetlenemedi: ${res.message || 'Hata'}`, 'error');
            }
        } catch (e) {
            showToast(`Cihaz ${z.deviceId} zimmetlenirken hata oluştu.`, 'error');
        }
    }
    pendingZimmetler = [];

    // 2. Ardından bekleyen iadeleri gerçekleştir
    for (const cihazId of pendingIadeler) {
        try {
            const cihaz = allCihazlar.find(c => c.id === cihazId); // reload'dan ÖNCE yakala
            const response = await fetch(`${API}/zimmet/cihaz/${cihazId}/iade`, { method: 'PUT' });
            const res = await response.json();
            if (!response.ok || !res.success) {
                showToast(`Cihaz ${cihazId} iade edilemedi: ${res.message || 'Hata'}`, 'error');
            } else if (person && cihaz) {
                addUpdateDraft(person, 'IADE', `${cihaz.donanimTipi || ''} - ${cihaz.markasi || ''} ${cihaz.modeli || ''} (Seri No: ${cihaz.seriNumarasi || '—'})`);
            }
        } catch (e) {
            showToast(`Cihaz ${cihazId} iade sırasında hata oluştu.`, 'error');
        }
    }
    pendingIadeler = [];
}

// GSM hattını YEDEK durumuna çeker (personel bağlantısını koparır, hat kalır)
async function gsmZimmetKaldir(gsmId) {
    if (!confirm('Bu hattın zimmeti kaldırılacak ve YEDEK durumuna alınacak. Emin misiniz?')) return;

    // Mevcut hat bilgilerini al, sadece personId'yi null yap
    const hat = allGsmHatlar.find(g => g.id === gsmId);
    if (!hat) return;

    const dto = {
        hatNumarasi: hat.hatNumarasi,
        operator: hat.operator,
        tarife: hat.tarife,
        donanimTipi: hat.donanimTipi,
        onay: hat.onay,
        personId: null  // Bağlantıyı kopar
    };

    try {
        const response = await fetch(`${API}/gsm/${gsmId}`, {
            method: 'PUT',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(dto)
        });
        const res = await response.json();
        if (res.success) {
            showToast('Hat YEDEK durumuna alındı.', 'success');

            const eskiPersonId = hat.personId || (hat.person ? hat.person.id : null);
            const person = eskiPersonId ? allPersonel.find(p => p.id === eskiPersonId) : null;
            if (person) {
                addUpdateDraft(person, 'IADE', `GSM Hattı - ${hat.operator || ''} (${hat.hatNumarasi || '—'})`);
            }

            await loadGsmLines(); // GSM tablosunu güncelle
            const p = allPersonel.find(x => x.id === currentPersonelId);
            if (p) loadZimmetler(p); // Personel modalını güncelle
        } else {
            throw new Error(res.message);
        }
    } catch (e) { showToast('İşlem başarısız: ' + e.message, 'error'); }
}

// GSM hattını sistemden tamamen siler
async function gsmSil(gsmId) {
    if (!confirm('Bu numara sistemden tamamen silinecek. Bu işlem geri alınamaz! Emin misiniz?')) return;

    const hat = allGsmHatlar.find(g => g.id === gsmId); // silmeden ÖNCE yakala

    try {
        const response = await fetch(`${API}/gsm/${gsmId}`, { method: 'DELETE' });
        const res = await response.json();
        if (res.success) {
            showToast('Numara sistemden silindi.', 'success');

            const eskiPersonId = hat && (hat.personId || (hat.person ? hat.person.id : null));
            const person = eskiPersonId ? allPersonel.find(p => p.id === eskiPersonId) : null;
            if (person) {
                addUpdateDraft(person, 'IADE', `GSM Hattı - ${hat.operator || ''} (${hat.hatNumarasi || '—'})`);
            }

            await loadGsmLines();
            const p = allPersonel.find(x => x.id === currentPersonelId);
            if (p) loadZimmetler(p);
        } else {
            throw new Error(res.message);
        }
    } catch (e) { showToast('Silme başarısız: ' + e.message, 'error'); }
}

async function savePersonel() {
    const id = document.getElementById('p-id').value;
    const dto = {
        ad: document.getElementById('p-adi').value,
        soyad: document.getElementById('p-soyadi').value,
        tcKimlikNo: document.getElementById('p-tcKimlikNo').value,
        gsmNo: document.getElementById('p-gsmNo').value, // GSM NO EKLENDİ
        kullaniciAdi: document.getElementById('p-kullaniciAdi').value,
        eposta: document.getElementById('p-eposta').value,
        lokasyon: document.getElementById('p-lokasyon').value,
        unvan: document.getElementById('p-unvan').value
    };

    const method = id ? 'PUT' : 'POST';
    const url = id ? `${API}/personel/${id}` : `${API}/personel`;

    try {
        const response = await fetch(url, {
            method,
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(dto)
        });
        const res = await response.json();

        if (response.ok && res.success) {
            // Bekleyen zimmet iade işlemlerini gerçekleştir
            if (pendingIadeler.length > 0 || pendingZimmetler.length > 0) {
                await _executeZimmetIslemleri();
            }
            showToast('Kayıt başarıyla güncellendi', 'success');
            closeModal('personel-modal');
            loadPersonel();
            await loadCihazlar();
        } else {
            throw new Error(res.message || 'Bilgileri kontrol edin.');
        }
    } catch (e) { showToast('Kayıt hatası: ' + e.message, 'error'); }
}

async function deletePersonel() {
    const id = document.getElementById('p-id').value;
    if (!confirm('Bu kaydı silmek istediğinize emin misiniz?')) return;
    try {
        await fetch(`${API}/personel/${id}`, { method: 'DELETE' });
        showToast('Kayıt silindi', 'success');
        closeModal('personel-modal');
        loadPersonel();
    } catch (e) { showToast('Silme başarısız', 'error'); }
}

// ==========================================
// 5. SİSTEM ODASI (FİLTRE KATILAŞTIRILDI)
// ==========================================
async function loadSistemOdasi() {
    renderSistemPlaceholder('depo-tbody', 9);
    renderSistemPlaceholder('calisanlar-tbody', 9);

    try {
        const timestamp = new Date().getTime();
        const r = await fetch(`${API}/devices?t=${timestamp}`).then(res => res.json());
        const allDev = r.data || [];

        // Filtreleme sadece Kategoriye bakar, Taşınabilirler buraya sızamaz
        const depo = allDev.filter(d => d.kategori === 'SISTEM_ODASI_DEPO');
        const aktif = allDev.filter(d => d.kategori === 'SISTEM_ODASI_AKTIF');

        _sistemDepo = depo;
        _sistemAktif = aktif;
        renderSistemTable('depo-tbody', depo);
        renderSistemTable('calisanlar-tbody', aktif);

        document.getElementById('stat-depo').textContent = depo.length;
        document.getElementById('stat-sistem').textContent = aktif.length;
    } catch (e) { console.error(e); }
}

function renderSistemTable(tbodyId, data) {
    const tbody = document.getElementById(tbodyId);

    // YENİ: arama filtresi
    const q = (document.getElementById('sistem-search')?.value || '').toLowerCase().trim();
    if (q) {
        data = data.filter(d =>
            (d.donanimTipi || '').toLowerCase().includes(q) ||
            (d.markasi || '').toLowerCase().includes(q) ||
            (d.modeli || '').toLowerCase().includes(q) ||
            (d.urunKodu || '').toLowerCase().includes(q) ||
            (d.seriNumarasi || '').toLowerCase().includes(q)
        );
    }

    if (!data.length) {
        tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state">📭 Kayıt bulunamadı</div></td></tr>';
        return;
    }

    tbody.innerHTML = data.map((d, i) => `
    <tr>
      <td>${i + 1}</td>
      <td><code>${d.destekAlinanTedarikci ? d.destekAlinanTedarikci.replace('İnvest Barkod: ', '') : '—'}</code></td>
      <td>${d.donanimTipi || '—'}</td>
      <td>${d.markasi || '—'}</td>
      <td>${d.modeli || '—'}</td>
      <td><span style="font-size:11px;color:var(--muted)">${d.urunKodu || '—'}</span></td>
      <td><code>${d.seriNumarasi || '—'}</code></td>
      <td><span class="badge badge-gray">${d.lokasyon || '—'}</span></td>
      <td>
        <button class="btn btn-sm btn-primary" onclick='openSistemModal("edit", ${JSON.stringify(d).replace(/'/g, "&#39;")})'>Düzenle</button>
      </td>
    </tr>
  `).join('');
}

// YENİ FONKSİYON: arama kutusundan tetiklenir
function filterSistemTable() {
    renderSistemTable('depo-tbody', _sistemDepo);
    renderSistemTable('calisanlar-tbody', _sistemAktif);
}

function openSistemModal(type, data) {
    document.getElementById('s-type').value = type;
    if (data && typeof data === 'object') {
        document.getElementById('sistem-modal-title').textContent = 'Cihaz Düzenle';
        document.getElementById('s-id').value = data.id || '';
        document.getElementById('s-cinsi').value = data.donanimTipi || '';
        document.getElementById('s-marka').value = data.markasi || '';
        document.getElementById('s-model').value = data.modeli || '';
        document.getElementById('s-seriNo').value = data.seriNumarasi || '';
        document.getElementById('s-barkod').value = (data.destekAlinanTedarikci || '').replace('İnvest Barkod: ', '');
        document.getElementById('s-durum').value = data.lokasyon || '';
        document.getElementById('s-urunKodu').value = data.urunKodu || '';
    } else {
        document.getElementById('sistem-modal-title').textContent = 'Yeni Cihaz Ekle';
        document.getElementById('s-id').value = '';
        ['s-barkod', 's-cinsi', 's-marka', 's-model', 's-urunKodu', 's-seriNo', 's-durum'].forEach(id => document.getElementById(id).value = '');
    }
    openModal('sistem-modal');
}

async function saveSistem() {
    const id = document.getElementById('s-id').value;
    const type = document.getElementById('s-type').value;

    const dto = {
        donanimTipi: document.getElementById('s-cinsi').value,
        markasi: document.getElementById('s-marka').value,
        modeli: document.getElementById('s-model').value,
        seriNumarasi: document.getElementById('s-seriNo').value,
        urunKodu: document.getElementById('s-urunKodu').value,
        lokasyon: document.getElementById('s-durum').value,
        destekAlinanTedarikci: "İnvest Barkod: " + document.getElementById('s-barkod').value,
        // BURASI ÇOK ÖNEMLİ: Cihazın nereye gideceğini bu etiket belirler
        kategori: type === 'depo' ? 'SISTEM_ODASI_DEPO' : 'SISTEM_ODASI_AKTIF',
        sorumluKisi: type === 'depo' ? 'DEPODA' : 'SİSTEM ODASI',
        onay: 'ONAYLI TEMİN EDİLMİŞTİR'
    };

    try {
        const url = id ? `${API}/devices/${id}` : `${API}/devices/insertDevice`;
        const res = await fetch(url, {
            method: id ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(dto)
        }).then(r => r.json());

        if (res.success) {
            showToast('Sistem odası kaydı güncellendi.', 'success');
            closeModal('sistem-modal');
            loadSistemOdasi();
        }
    } catch (e) { showToast('Kayıt başarısız!', 'error'); }
}

function renderSistemPlaceholder(tbodyId, cols) {
    document.getElementById(tbodyId).innerHTML = `<tr><td colspan="${cols}"><div class="loading"><div class="loading-spinner"></div><br>Yükleniyor...</div></td></tr>`;
}

// ==========================================
// 6. CİHAZ (MODAL) İŞLEMLERİ
// ==========================================
async function openCihazModal(id) {
    try {
        if (allPersonel.length === 0) await loadPersonel(); // Personel listesini garantiye al

        const r = await fetch(`${API}/devices/${id}`);
        const res = await r.json();
        const c = res.data;
        document.getElementById('cihaz-modal-title').textContent = 'Cihaz Düzenle';
        document.getElementById('cihaz-id').value = c.id;
        document.getElementById('f-donanimTipi').value = c.donanimTipi || '';
        document.getElementById('f-markasi').value = c.markasi || '';
        document.getElementById('f-modeli').value = c.modeli || '';
        document.getElementById('f-seriNumarasi').value = c.seriNumarasi || '';
        document.getElementById('f-agAdresi').value = c.agAdresi || '';
        document.getElementById('f-donanimAdresi').value = c.donanimAdresiKablolu || '';
        document.getElementById('f-makineAdi').value = c.makineAdi || '';
        document.getElementById('f-lokasyon').value = c.lokasyon || '';
        document.getElementById('f-tedarikci').value = c.destekAlinanTedarikci || '';
        document.getElementById('f-onayDurumu').value = c.onay || 'ONAYLI TEMİN EDİLMİŞTİR';
        document.getElementById('f-notlar').value = c.notlar || '';
        document.getElementById('f-durum').value = c.durum || 'SAĞLAM';
        document.getElementById('f-garantiBitis').value = c.garantiBitisTarihi || '';
        document.getElementById('f-arizaSorumlu').value = c.arizaSorumlu || '';
        document.getElementById('cihaz-delete-btn').style.display = 'inline-flex';

        // Yüklenen cihazın durumuna göre "Arıza Sorumlusu" alanını göster/gizle
        // (autoFill=false: kayıtlı değerin üzerine otomatik metin yazılmasın)
        toggleArizaField(false);

        // EĞER ZATEN ZİMMETLİYSE ARAMA KUTUSUNDA GÖSTER
        clearSelectedPersonel();
        cihazModalOrijinalPersonId = null;
        if (c.tcKimlikNo) {
            const p = allPersonel.find(x => x.tcKimlikNo === c.tcKimlikNo);
            if (p) {
                selectModalPersonel(p.id, `${p.ad} ${p.soyad}`, p.unvan);
                cihazModalOrijinalPersonId = p.id;
            }
        }

        openModal('cihaz-modal');
    } catch (e) { showToast('Cihaz yüklenemedi', 'error'); }
}

// EKSİKTİ - eklendi: durum "ARIZALI" değilse arıza sorumlusu alanını gizler
// autoFill=true ise (kullanıcı elle "ARIZALI" seçtiğinde) alanı otomatik dolduruyor;
// autoFill=false/undefined ise (mevcut kaydı düzenlemek için modal açılırken) mevcut kayıtlı
// metnin üzerine yazmadan sadece görünürlüğü ayarlıyor.
function toggleArizaField(autoFill) {
    const durumEl = document.getElementById('f-durum');
    const fieldEl = document.getElementById('f-arizaSorumlu');
    if (!durumEl || !fieldEl) return; // element yoksa sessizce çık, hata fırlatma

    const isArizali = durumEl.value === 'ARIZALI';
    // Varsa sarmalayıcı (wrapper) elementi gizle/göster, yoksa alanın kendisini
    const wrapper = fieldEl.closest('.form-group') || fieldEl.parentElement || fieldEl;
    wrapper.style.display = isArizali ? '' : 'none';

    if (isArizali && autoFill) {
        const selectedId = document.getElementById('f-selectedPersonelId')?.value;
        // Arama kutusu boşaltılmış olabilir (İptal ile kaldırılmış) - o durumda modal açıldığındaki
        // ORİJİNAL zimmetli kişiyi hatırlayıp onun unvanını kullan
        const effectiveId = selectedId ? parseInt(selectedId) : cihazModalOrijinalPersonId;
        const person = effectiveId ? allPersonel.find(p => p.id === effectiveId) : null;
        const unvan = person ? (person.unvan || 'Sorumlu') : 'Sorumlu';
        fieldEl.value = `Yedek - ${unvan} Arızalı`;
    }
}

async function openCreateCihazModal() {
    if (allPersonel.length === 0) await loadPersonel(); // Personel listesini garantiye al

    document.getElementById('cihaz-modal-title').textContent = 'Yeni Cihaz Ekle';
    document.getElementById('cihaz-id').value = '';
    ['f-donanimTipi','f-markasi','f-modeli','f-seriNumarasi','f-agAdresi','f-donanimAdresi','f-makineAdi','f-lokasyon','f-tedarikci','f-notlar','f-garantiBitis','f-arizaSorumlu'].forEach(id => document.getElementById(id).value = '');    document.getElementById('cihaz-delete-btn').style.display = 'none';
    document.getElementById('f-durum').value = 'SAĞLAM';
    toggleArizaField();

    // Arama kutusunu temizle
    clearSelectedPersonel();
    cihazModalOrijinalPersonId = null;
    openModal('cihaz-modal');
}
// ==========================================
// YENİ PERSONEL EKLEME FONKSİYONU
// ==========================================
function openCreatePersonelModal() {
    currentPersonelId = null;
    currentPersonelTc = null;
    pendingIadeler = [];
    pendingZimmetler = [];

    document.getElementById('personel-modal-title').textContent = 'Yeni Personel Ekle';
    document.getElementById('p-id').value = '';
    document.getElementById('p-adi').value = '';
    document.getElementById('p-soyadi').value = '';
    document.getElementById('p-tcKimlikNo').value = '';
    document.getElementById('p-gsmNo').value = '';
    document.getElementById('p-kullaniciAdi').value = '';
    document.getElementById('p-eposta').value = '';
    document.getElementById('p-lokasyon').value = 'Ankara';
    document.getElementById('p-unvan').value = '';

    // Yeni kayıtta Sil ve Zimmet Ata butonlarını gizle
    document.getElementById('personel-delete-btn').style.display = 'none';
    document.getElementById('zimmet-ata-btn').style.display = 'none';

    // Cihazları arka planda hazırla
    if (allCihazlar.length === 0) {
        loadCihazlar();
    }

    const listEl = document.getElementById('zimmet-list');
    if (listEl) listEl.innerHTML = '<div style="font-size:12px;color:var(--muted);padding:8px 0">Personel kaydedildikten sonra zimmet atayabilirsiniz.</div>';

    openModal('personel-modal');
}
async function saveCihaz() {
    try {
        const id = document.getElementById('cihaz-id').value;

        // Yardımcı: element yoksa hata fırlatmak yerine boş string döndür + konsola uyarı bas
        const val = (elId) => {
            const el = document.getElementById(elId);
            if (!el) { console.warn('Element bulunamadı:', elId); return ''; }
            return el.value;
        };

        const dto = {
            donanimTipi: val('f-donanimTipi'),
            markasi: val('f-markasi'),
            modeli: val('f-modeli'),
            seriNumarasi: val('f-seriNumarasi'),
            agAdresi: val('f-agAdresi'),
            donanimAdresiKablolu: val('f-donanimAdresi'),
            makineAdi: val('f-makineAdi'),
            lokasyon: val('f-lokasyon'),
            destekAlinanTedarikci: val('f-tedarikci'),
            onay: val('f-onayDurumu'),
            notlar: val('f-notlar'),
            durum: val('f-durum'),
            garantiBitisTarihi: val('f-garantiBitis') || null,
            arizaSorumlu: val('f-arizaSorumlu') || null,
            kategori: 'TASINABILIR'
        };

        const url = id ? `${API}/devices/${id}` : `${API}/devices/insertDevice`;
        const response = await fetch(url, { method: id ? 'PUT' : 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify(dto) });
        const res = await response.json();

        if (response.ok && res.success) {
            // CİHAZ KAYDEDİLDİ! ŞİMDİ ZİMMETİ KONTROL EDELİM
            const savedDeviceId = id ? id : res.data.id; // Backend'den dönen yeni cihaz ID'si
            const secilenPersonelIdRaw = val('f-selectedPersonelId');
            const secilenPersonelId = secilenPersonelIdRaw ? parseInt(secilenPersonelIdRaw) : null;
            const secilenPerson = secilenPersonelId ? allPersonel.find(p => p.id === secilenPersonelId) : null;
            const originalPersonId = cihazModalOrijinalPersonId;
            const originalPerson = originalPersonId ? allPersonel.find(p => p.id === originalPersonId) : null;

            const cihazAciklama = `${dto.donanimTipi || ''} - ${dto.markasi || ''} ${dto.modeli || ''} (Seri No: ${dto.seriNumarasi || '—'})`;

            if (savedDeviceId && dto.durum === 'ARIZALI') {
                // CİHAZ ARIZALANDI: zimmetli biri varsa (eski ya da o an seçili) otomatik iade al
                try {
                    const iadeResponse = await fetch(`${API}/zimmet/cihaz/${savedDeviceId}/iade`, { method: 'PUT' });
                    const iadeRes = await iadeResponse.json();
                    const iadeHedefKisi = originalPerson || secilenPerson;
                    if (iadeResponse.ok && iadeRes.success) {
                        if (iadeHedefKisi) addUpdateDraft(iadeHedefKisi, 'IADE', `${cihazAciklama} — arıza nedeniyle iade alındı`);
                    } else if (originalPersonId) {
                        // Zaten zimmetli biri OLMASI beklenirken iade başarısız oldu - bunu göster
                        showToast('Zimmet iade edilemedi: ' + (iadeRes.message || 'bilinmeyen hata'), 'error');
                        console.error('Zimmet iade hatası (ARIZALI):', iadeRes);
                    }
                } catch (e) {
                    if (originalPersonId) {
                        showToast('Zimmet iade isteği başarısız: ' + e.message, 'error');
                        console.error('Zimmet iade isteği hatası (ARIZALI):', e);
                    }
                }
            } else if (savedDeviceId && originalPersonId && originalPersonId !== secilenPersonelId) {
                // KİŞİ DEĞİŞTİ YA DA KALDIRILDI ("X" ile iptal edildi): ÖNCE eski kişiden iade al
                try {
                    const iadeResponse = await fetch(`${API}/zimmet/cihaz/${savedDeviceId}/iade`, { method: 'PUT' });
                    const iadeRes = await iadeResponse.json();
                    if (iadeResponse.ok && iadeRes.success) {
                        if (originalPerson) addUpdateDraft(originalPerson, 'IADE', cihazAciklama);
                    } else {
                        showToast('Eski zimmet iade edilemedi: ' + (iadeRes.message || 'bilinmeyen hata'), 'error');
                        console.error('Zimmet iade hatası (kişi değişti/kaldırıldı):', iadeRes);
                    }
                } catch (e) {
                    showToast('Eski zimmet iade isteği başarısız: ' + e.message, 'error');
                    console.error('Zimmet iade isteği hatası (kişi değişti/kaldırıldı):', e);
                }

                if (secilenPersonelId) {
                    // Sonra (varsa) yeni seçilen kişiye ata
                    await fetch(`${API}/zimmet`, {
                        method: 'POST',
                        headers: {'Content-Type': 'application/json'},
                        body: JSON.stringify({
                            deviceId: parseInt(savedDeviceId),
                            personId: secilenPersonelId,
                            notlar: 'Cihaz kaydı sırasında sistem tarafından otomatik atandı.'
                        })
                    });
                    if (secilenPerson) {
                        addUpdateDraft(secilenPerson, 'VERILDI', cihazAciklama);
                    }
                }
            } else if (savedDeviceId && secilenPersonelId && !originalPersonId) {
                // Daha önce kimseye zimmetli değildi, şimdi yeni bir atama yapılıyor
                await fetch(`${API}/zimmet`, {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({
                        deviceId: parseInt(savedDeviceId),
                        personId: secilenPersonelId,
                        notlar: 'Cihaz kaydı sırasında sistem tarafından otomatik atandı.'
                    })
                });
                if (secilenPerson) {
                    addUpdateDraft(secilenPerson, 'VERILDI', cihazAciklama);
                }
            }
            // else: secilenPersonelId === originalPersonId -> değişiklik yok, hiçbir şey yapma

            showToast('Cihaz ve Zimmet bilgileri başarıyla kaydedildi!', 'success');
            closeModal('cihaz-modal');
            loadCihazlar(); // Tabloyu yenile
        } else {
            throw new Error(res.message || 'Lütfen bilgileri kontrol edin.');
        }
    } catch (e) { showToast('Kayıt başarısız: ' + e.message, 'error'); }
}

async function deleteCihaz() {
    const id = document.getElementById('cihaz-id').value;
    if (!confirm('Bu cihazı silmek istediğinize emin misiniz?')) return;
    try {
        const r = await fetch(`${API}/devices/${id}`, { method: 'DELETE' });
        showToast('Cihaz silindi', 'success');
        closeModal('cihaz-modal');
        loadCihazlar();
    } catch (e) { showToast('Silme başarısız', 'error'); }
}

// ==========================================
// 7. EXCEL YÖNETİMİ VE YARDIMCILAR
// ==========================================
function exportExcel() {
    window.location.href = `${API}/excel/indir`;
    showToast('Excel indiriliyor...', 'success');
}

async function handleFileSelect(event) {
    const file = event.target.files[0];
    if (file) await uploadFile(file);
}

async function handleFileDrop(event) {
    event.preventDefault();
    document.getElementById('upload-zone').classList.remove('drag-over');
    const file = event.dataTransfer.files[0];
    if (file && file.name.endsWith('.xlsx')) await uploadFile(file);
    else showToast('Lütfen .xlsx dosyası seçin', 'error');
}

async function uploadFile(file) {
    const statusEl = document.getElementById('upload-status');
    statusEl.innerHTML = '<div class="loading"><div class="loading-spinner"></div><br>Yükleniyor...</div>';
    const formData = new FormData();
    formData.append('file', file);
    try {
        const r = await fetch(`${API}/excel/upload`, { method: 'POST', body: formData });
        const text = await r.text();
        if (r.ok) {
            statusEl.innerHTML = `<div class="toast success" style="max-width:400px">✓ ${text}</div>`;
            showToast('Excel başarıyla yüklendi!', 'success');
            loadStats();
        } else {
            throw new Error(text);
        }
    } catch (e) {
        statusEl.innerHTML = `<div class="toast error" style="max-width:400px">✗ ${e.message}</div>`;
        showToast('Yükleme başarısız', 'error');
    }
}

// ==========================================
// 8. GÜNCELLEMELER (ZİMMET VERİLDİ / İADE) - E-POSTA TASLAKLARI
// ==========================================

// Bir kişi için VERILDI ya da IADE tipinde bekleyen (henüz taslağı oluşturulmamış)
// bir kayıt varsa ona ekler, yoksa yeni kayıt açar. Böylece aynı kişide art arda
// birden fazla değişiklik olursa hepsi TEK taslakta, ama farklı kişiler için
// AYRI AYRI taslaklarda toplanır.
function addUpdateDraft(person, type, itemLabel) {
    if (!person) return;

    let draft = allUpdateDrafts.find(d => d.personId === person.id && d.type === type && !d.sent);
    if (!draft) {
        draft = {
            id: ++_updateDraftCounter,
            personId: person.id,
            personName: `${person.ad || ''} ${person.soyad || ''}`.trim(),
            personEmail: person.eposta || '',
            type: type, // 'VERILDI' | 'IADE'
            items: [],
            createdAt: new Date(),
            sent: false
        };
        allUpdateDrafts.unshift(draft);
    }
    if (!draft.items.includes(itemLabel)) draft.items.push(itemLabel);

    updateGuncellemelerBadge();
    // Sayfa açıksa anında yenile
    const pg = document.getElementById('page-guncellemeler');
    if (pg && pg.classList.contains('active')) renderGuncellemeler();
}

function updateGuncellemelerBadge() {
    const badge = document.getElementById('guncellemeler-badge');
    if (!badge) return; // HTML'e badge eklenmediyse sessizce geç
    const bekleyen = allUpdateDrafts.filter(d => !d.sent).length;
    if (bekleyen > 0) {
        badge.textContent = bekleyen;
        badge.style.display = 'inline-flex';
    } else {
        badge.style.display = 'none';
    }
}

function renderGuncellemeler() {
    const grid = document.getElementById('guncellemeler-list');
    if (!grid) return; // HTML tarafı henüz eklenmediyse hata verme

    if (allUpdateDrafts.length === 0) {
        grid.innerHTML = '<div style="grid-column:1/-1"><div class="empty-state">📭 Henüz bir güncelleme yok. Bir zimmet atandığında veya iade alındığında ilgili personel burada otomatik olarak görünür.</div></div>';
        return;
    }

    grid.innerHTML = allUpdateDrafts.map(d => {
        const initials = (d.personName || '??').trim().split(/\s+/).map(s => s[0]).filter(Boolean).slice(0, 2).join('').toUpperCase();
        const baslik = d.type === 'VERILDI' ? 'Zimmet Verildi' : 'Zimmet Teslim Alındı';
        const badgeClass = d.type === 'VERILDI' ? 'badge-blue' : 'badge-green';
        const durumEtiketi = d.sent
            ? '<span class="badge badge-gray">Taslak oluşturuldu</span>'
            : '<span class="badge badge-amber">Bekliyor</span>';
        const ozet = d.items.length > 1
            ? `${d.items[0]} <span style="color:var(--muted)">+${d.items.length - 1} diğer</span>`
            : (d.items[0] || '');

        return `
        <div class="person-card" onclick="olusturMailTaslagi(${d.id})" title="Taslak oluşturmak için tıklayın" style="cursor:pointer;">
          <div class="person-avatar">${initials}</div>
          <div class="person-name">${d.personName}</div>
          <div style="margin:6px 0"><span class="badge ${badgeClass}">${baslik}</span></div>
          <div style="font-size:11px;color:var(--muted);padding:0 6px">${ozet}</div>
          <div class="person-meta" style="margin-top:8px;display:flex;gap:6px;align-items:center;justify-content:center">
            ${durumEtiketi}
            <button class="btn btn-sm btn-danger" style="font-size:10px" onclick="event.stopPropagation(); removeUpdateDraft(${d.id})">Kaldır</button>
          </div>
        </div>`;
    }).join('');
}

function removeUpdateDraft(id) {
    allUpdateDrafts = allUpdateDrafts.filter(d => d.id !== id);
    updateGuncellemelerBadge();
    renderGuncellemeler();
}

// Kişi için hazırlanan taslağın konu/gövdesini ekranda bir önizleme modalında gösterir.
// Böylece varsayılan mail programı tanımlı olmasa bile (mailto sessizce başarısız olsa bile)
// içerik kullanıcının elinde kalır: kopyalanabilir veya isterse mailto ile açılmayı deneyebilir.
// Sabit bir yönetici/IT e-postasına otomatik gitmesini istersen ADMIN_EMAIL sabitini doldurman yeterli.
const ADMIN_EMAIL = ''; // örn: 'it@sirket.com' — boş bırakılırsa "Kime" alanı boş açılır
let _aktifMailDraftId = null;

function olusturMailTaslagi(id) {
    const d = allUpdateDrafts.find(x => x.id === id);
    if (!d) return;

    _aktifMailDraftId = id;

    const esyaListesi = d.items.map(i => `- ${i}`).join('\n');

    const konu = d.type === 'VERILDI'
        ? `Zimmet Bildirimi - ${d.personName}`
        : `Zimmet İade Bildirimi - ${d.personName}`;

    const govde = d.type === 'VERILDI'
        ? `${d.personName} adlı personel, aşağıdaki zimmetli eşyaları teslim almıştır:\n\n${esyaListesi}\n\nBilgilerinize sunarız.`
        : `${d.personName} adlı personel, aşağıdaki zimmetli eşyaları teslim etmiştir:\n\n${esyaListesi}\n\nBilgilerinize sunarız.`;

    d.sent = true; // "taslağı oluşturuldu" olarak işaretle; bir sonraki değişiklik yeni bir taslak açar
    updateGuncellemelerBadge();
    renderGuncellemeler();

    const toEl = document.getElementById('mail-draft-to');
    const subjEl = document.getElementById('mail-draft-subject');
    const bodyEl = document.getElementById('mail-draft-body');

    if (toEl && subjEl && bodyEl) {
        // Modal HTML'e eklendiyse: içeriği önizlemede göster
        toEl.value = ADMIN_EMAIL || '';
        subjEl.value = konu;
        bodyEl.value = govde;
        openModal('mail-draft-modal');
    } else {
        // Modal henüz HTML'e eklenmediyse eski davranışa (doğrudan mailto denemesi) geri dön
        const mailto = `mailto:${encodeURIComponent(ADMIN_EMAIL)}?subject=${encodeURIComponent(konu)}&body=${encodeURIComponent(govde)}`;
        window.location.href = mailto;
    }
}

// Önizleme modalındaki bilgilerle mailto denemesi yapar (kullanıcı tıklamasıyla tetiklendiği için
// tarayıcı/işletim sistemi tarafında programatik yönlendirmeye göre daha güvenilir çalışır).
function mailUygulamasindaAc() {
    const to = document.getElementById('mail-draft-to')?.value || '';
    const subject = document.getElementById('mail-draft-subject')?.value || '';
    const body = document.getElementById('mail-draft-body')?.value || '';
    const mailto = `mailto:${encodeURIComponent(to)}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;
    window.location.href = mailto;
}

// Konu + içerik metnini panoya kopyalar (mail programı açılmasa da elle yapıştırıp gönderebilirsin).
function kopyalaMailIcerik() {
    const subject = document.getElementById('mail-draft-subject')?.value || '';
    const body = document.getElementById('mail-draft-body')?.value || '';
    const tumIcerik = `Konu: ${subject}\n\n${body}`;

    if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(tumIcerik)
            .then(() => showToast('İçerik panoya kopyalandı.', 'success'))
            .catch(() => showToast('Kopyalama başarısız, metni elle seçip kopyalayabilirsiniz.', 'error'));
    } else {
        showToast('Tarayıcınız otomatik kopyalamayı desteklemiyor, metni elle seçip kopyalayabilirsiniz.', 'error');
    }
}

function garantiBadge(garantiBitisTarihi) {


    if (!garantiBitisTarihi) return '<span class="badge badge-gray">—</span>';
    const datePattern = /^\d{4}-\d{2}-\d{2}$/;
    if (datePattern.test(garantiBitisTarihi)) {
        const today = new Date(); today.setHours(0,0,0,0);
        const bitis = new Date(garantiBitisTarihi); bitis.setHours(0,0,0,0);
        if (bitis < today) {
            const gun = Math.floor((today - bitis) / 86400000);
            return `<span class="badge badge-red" title="Garanti ${gun} gün önce bitti (${garantiBitisTarihi})">Bitti</span>`;
        }
        const gun = Math.floor((bitis - today) / 86400000);
        if (gun <= 30) return `<span class="badge badge-amber" title="${garantiBitisTarihi} — ${gun} gün kaldı">Son ${gun}g</span>`;
        return `<span class="badge badge-green" title="${garantiBitisTarihi} — ${gun} gün kaldı">Aktif</span>`;
    }
    const up = garantiBitisTarihi.toUpperCase();
    if (up.includes('BİTMİŞTİR')) return '<span class="badge badge-red">Bitti</span>';
    if (up.includes('DEVAM') || up.includes('GARANTİLİ') || up.includes('GEÇERLİ')) return '<span class="badge badge-green">Aktif</span>';
    if (up.includes('CARE') || up.includes('SMART') || up.includes('PACK') || up.includes('KAPSAMLI') || up.includes('SÖZLEŞME') || up.includes('KONTRAT')) return '<span class="badge badge-blue">Sözleşmeli</span>';
    if (!garantiBitisTarihi.trim()) return '<span class="badge badge-gray">—</span>';
    return `<span class="badge badge-amber" title="${garantiBitisTarihi}">Belirsiz</span>`;
}

function durumBadge(durum) {
    if (!durum || durum === 'SAĞLAM') return '<span class="badge badge-green">SAĞLAM</span>';
    if (durum === 'ARIZALI') return '<span class="badge badge-amber">ARIZALI</span>';
    if (durum === 'KAYIP') return '<span class="badge badge-red">KAYIP</span>';
    return `<span class="badge badge-gray">${durum}</span>`;
}



// ==========================================
// CİHAZ MODALI İÇİNDEKİ AKILLI PERSONEL ARAMA
// ==========================================
function filterModalPersonel() {
    const input = document.getElementById('f-personelSearch').value.toLowerCase();
    const listDiv = document.getElementById('f-personelList');
    listDiv.innerHTML = '';

    if (input.length < 2) {
        listDiv.style.display = 'none';
        return;
    }

    const filtered = allPersonel.filter(p =>
        (p.ad + ' ' + (p.soyad || '')).toLowerCase().includes(input) ||
        (p.unvan || '').toLowerCase().includes(input)
    );

    if (filtered.length === 0) {
        listDiv.innerHTML = '<div style="padding:10px; color:var(--muted); font-size:12px;">Personel bulunamadı...</div>';
    } else {
        filtered.forEach(p => {
            const div = document.createElement('div');
            div.style.cssText = "padding:10px; cursor:pointer; border-bottom:1px solid var(--border); font-size:13px; transition: background 0.2s;";
            div.innerHTML = `<strong>${p.ad} ${p.soyad}</strong> <span style="color:var(--muted); font-size:11px;">- ${p.unvan || 'Unvansız'}</span>`;
            div.onmouseover = () => div.style.background = 'var(--bg3)';
            div.onmouseout = () => div.style.background = 'transparent';

            // Tıklandığında kişiyi seç
            div.onclick = () => selectModalPersonel(p.id, `${p.ad} ${p.soyad}`, p.unvan);
            listDiv.appendChild(div);
        });
    }
    listDiv.style.display = 'block';
}

function selectModalPersonel(id, name, unvan) {
    document.getElementById('f-selectedPersonelId').value = id;
    document.getElementById('f-selectedName').innerHTML = `Seçilen Personel: <b>${name}</b> (${unvan || ''})`;

    document.getElementById('f-selectedPersonelLabel').style.display = 'flex';
    document.getElementById('f-personelSearch').style.display = 'none';
    document.getElementById('f-personelList').style.display = 'none';
    document.getElementById('f-personelSearch').value = '';
}

function clearSelectedPersonel() {
    document.getElementById('f-selectedPersonelId').value = '';
    document.getElementById('f-selectedPersonelLabel').style.display = 'none';
    document.getElementById('f-personelSearch').style.display = 'block';
    document.getElementById('f-personelSearch').focus();
}

function openModal(id) { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }
document.querySelectorAll('.modal-overlay').forEach(overlay => {
    overlay.addEventListener('click', function(e) {
        if (e.target === this) this.classList.remove('open');
    });
});

function showToast(msg, type = 'success') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `<span>${type === 'success' ? '✓' : '✗'}</span> ${msg}`;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3500);
}

showPage('welcome');