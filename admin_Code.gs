/**
 * =========================================================================================
 * KODE APPS SCRIPT LENGKAP (Code.gs) - BLUD SPAM NAGEKEO
 * Terintegrasi penuh dengan Aplikasi Android:
 * 1. Kuota Global & Kuota Per User (Masing-masing warga memiliki kuota & bisa minta Top-Up)
 * 2. Pendaftaran, Verifikasi PIN & Permohonan Tambah Kuota Warga
 * 3. Pelaporan Pengaduan Masyarakat (Pipa Bocor, Air Keruh, Air Macet, dll) & Tracking
 * 4. Permohonan Sambungan Rumah Baru (SR) & Tracking
 * 5. Pengelolaan 5 Banner Unsplash Dinamis
 * 6. Pemantauan Jadwal & Status Aliran Air Per Zona
 * 7. Dashboard Admin Web Interaktif (bisa dibuka via browser dengan doGet)
 * =========================================================================================
 */

const SHEET_PENGADUAN = 'Pengaduan';
const SHEET_PIN = 'PendaftarPIN';
const SHEET_SAMBUNGAN = 'SambunganBaru';
const SHEET_KUOTA = 'PengaturanKuota';
const SHEET_BANNER = 'BannerPromosi';
const SHEET_JADWAL = 'JadwalAir';

const DEFAULT_GLOBAL_QUOTA = 500;
const DEFAULT_USER_QUOTA = 5; // Default kuota awal per warga saat mendaftar

/**
 * Endpoint Web: Membuka Dashboard Admin saat link diakses via Browser
 */
function doGet(e) {
  ensureSheetsAdmin_();
  return HtmlService.createHtmlOutput(getAdminDashboardHtml_())
    .setTitle('Dashboard Admin BLUD SPAM Nagekeo')
    .addMetaTag('viewport', 'width=device-width, initial-scale=1')
    .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL);
}

/**
 * Endpoint API: Menangani permintaan data dari Aplikasi Android & Dashboard Admin
 */
function doPost(e) {
  try {
    const lock = LockService.getScriptLock();
    if (!lock.tryLock(15000)) {
      return jsonOutput_({ ok: false, error: 'Server sibuk, silakan coba beberapa saat lagi.' });
    }

    let request = {};
    try {
      request = JSON.parse(e.postData.contents);
    } catch (err) {
      return jsonOutput_({ ok: false, error: 'Format JSON permintaan tidak valid.' });
    }

    const action = request.action || request.name || '';
    let result;

    switch (action) {
      // 1. Kuota
      case 'getQuota':
        result = getQuotaConfig_();
        break;
      case 'updateQuota':
        result = updateQuotaConfig_(request);
        break;

      // 2. Registrasi & PIN Warga
      case 'requestPin':
        result = requestCitizenPin_(request);
        break;
      case 'verifyPin':
        result = verifyCitizenPin_(request);
        break;
      case 'requestQuotaTopUp':
        result = requestQuotaTopUp_(request);
        break;

      // 3. Pengaduan Masyarakat
      case 'submitComplaint':
        result = submitCitizenComplaint_(request);
        break;
      case 'trackComplaint':
        result = trackComplaintByNumber_(request);
        break;

      // 4. Sambungan Rumah Baru (SR)
      case 'submitNewConnection':
        result = submitNewConnection_(request);
        break;
      case 'trackNewConnection':
        result = trackNewConnectionByNumber_(request);
        break;

      // 5. Banner & Jadwal Air
      case 'getBanners':
        result = getBanners_();
        break;
      case 'updateBanner':
        result = updateBanner_(request);
        break;
      case 'getWaterSchedule':
        result = getWaterSchedule_();
        break;

      // 6. Admin Panel
      case 'adminLogin':
        result = adminLogin_(request);
        break;
      case 'listAdminUsers':
        result = listAdminUsers_();
        break;
      case 'updateUserQuota':
        result = updateUserQuota_(request);
        break;
      case 'listAdminComplaints':
        result = listAdminComplaints_(request);
        break;
      case 'updateComplaintStatus':
        result = updateComplaintStatus_(request);
        break;
      case 'listAdminConnections':
        result = listAdminConnections_(request);
        break;
      case 'updateConnectionStatus':
        result = updateConnectionStatus_(request);
        break;

      default:
        throw new Error('Aksi tidak dikenal: ' + action);
    }

    return jsonOutput_({ ok: true, data: result });
  } catch (err) {
    return jsonOutput_({ ok: false, error: err.message || String(err) });
  } finally {
    try { LockService.getScriptLock().releaseLock(); } catch (e) {}
  }
}

/* ===================== FUNGSI DATABASE SHEET ===================== */

function getSs_() {
  return typeof SS_ID !== 'undefined' && SS_ID ? SpreadsheetApp.openById(SS_ID) : SpreadsheetApp.getActiveSpreadsheet();
}

function ensureSheetsAdmin_() {
  const ss = getSs_();
  ensureSheetCustom_(ss, SHEET_PENGADUAN, [
    'ID', 'TrackingID', 'CitizenName', 'CitizenEmail', 'Phone', 'Category', 'Location', 'Description', 'PinUsed', 'Status', 'AdminNote', 'CreatedAt'
  ]);
  ensureSheetCustom_(ss, SHEET_PIN, [
    'Email', 'Name', 'Phone', 'PIN', 'TotalQuota', 'UsedQuota', 'TopUpRequested', 'CreatedAt'
  ]);
  ensureSheetCustom_(ss, SHEET_SAMBUNGAN, [
    'ID', 'TrackingID', 'ApplicantName', 'Phone', 'Address', 'BuildingType', 'Status', 'AdminNote', 'CreatedAt'
  ]);
  ensureSheetCustom_(ss, SHEET_KUOTA, [
    'TotalQuota', 'UsedQuota'
  ]);
  ensureSheetCustom_(ss, SHEET_BANNER, [
    'ID', 'Title', 'Subtitle', 'Tag', 'ImageUrl', 'Detail'
  ]);
  ensureSheetCustom_(ss, SHEET_JADWAL, [
    'AreaName', 'Status', 'Pressure', 'ScheduleNote'
  ]);

  // Inisialisasi Kuota Global
  const sheetQ = ss.getSheetByName(SHEET_KUOTA);
  if (sheetQ.getLastRow() < 2) {
    sheetQ.appendRow([DEFAULT_GLOBAL_QUOTA, 0]);
  }

  // Inisialisasi 5 Banner Unsplash
  const sheetB = ss.getSheetByName(SHEET_BANNER);
  if (sheetB.getLastRow() < 2) {
    sheetB.appendRow([1, 'Pasokan Air Bersih Terjaga 24 Jam', 'Dari Mata Air Alami Pegunungan Nagekeo', 'Kualitas Prima', 'https://images.unsplash.com/photo-1548839140-29a749e1bc4e?w=800&auto=format&fit=crop&q=80', 'Air pegunungan jernih, higienis, dan terdistribusi merata.']);
    sheetB.appendRow([2, 'Pemeliharaan Rutin Jaringan Distribusi', 'Optimalisasi Pipa Transmisi Utama', 'Teknik Lapangan', 'https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=800&auto=format&fit=crop&q=80', 'Pencucian pipa berkala untuk mencegah endapan sedimen.']);
    sheetB.appendRow([3, 'Uji Kualitas Higienitas Air Teratur', 'Standar Baku Mutu Permenkes', 'Uji Lab', 'https://images.unsplash.com/photo-1576086213369-97a306d36557?w=800&auto=format&fit=crop&q=80', 'Pemeriksaan mikrobiologi dan kimiawi terakreditasi berkala.']);
    sheetB.appendRow([4, 'Program Pasang Baru Sambungan Rumah', 'Proses Cepat & Biaya Transparan', 'Pelayanan Prima', 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800&auto=format&fit=crop&q=80', 'Pemasangan meteran air resmi bersertifikat SNI.']);
    sheetB.appendRow([5, 'Gerakan Hemat & Peduli Air Bersih', 'Jaga Keberlanjutan Sumber Mata Air', 'Edukasi Warga', 'https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=800&auto=format&fit=crop&q=80', 'Laporkan kebocoran pipa di sekitar Anda melalui aplikasi.']);
  }

  // Inisialisasi Jadwal Distribusi Air
  const sheetJ = ss.getSheetByName(SHEET_JADWAL);
  if (sheetJ.getLastRow() < 2) {
    sheetJ.appendRow(['Zona 1: Mbay & Sekitarnya', 'Normal Mengalir', '1.8 - 2.2 Bar', 'Mengalir lancar 24 jam']);
    sheetJ.appendRow(['Zona 2: Kelurahan Danga & Blok C', 'Normal Mengalir', '1.5 - 1.9 Bar', 'Mengalir lancar 24 jam']);
    sheetJ.appendRow(['Zona 3: Desa Aeramo & Kawasan Pesisir', 'Tekanan Rendah', '1.0 - 1.2 Bar', 'Pengisian tandon atas bertahap']);
    sheetJ.appendRow(['Zona 4: Pelabuhan Marapokot', 'Pemeliharaan Pipa', '0.5 Bar', 'Pembersihan pipa s.d 17:00 WITA']);
  }
}

/* ===================== IMPLEMENTASI FITUR API ===================== */

function getQuotaConfig_() {
  ensureSheetsAdmin_();
  const ss = getSs_();
  const sheet = ss.getSheetByName(SHEET_KUOTA);
  const data = sheet.getDataRange().getDisplayValues();
  return {
    totalQuota: Number(data[1][0]) || DEFAULT_GLOBAL_QUOTA,
    usedQuota: Number(data[1][1]) || 0
  };
}

function updateQuotaConfig_(req) {
  ensureSheetsAdmin_();
  const newTotal = Number(req.totalQuota);
  if (!Number.isFinite(newTotal) || newTotal < 100) {
    throw new Error('Total kuota tidak valid (minimal 100).');
  }
  const ss = getSs_();
  ss.getSheetByName(SHEET_KUOTA).getRange(2, 1).setValue(newTotal);
  return getQuotaConfig_();
}

function requestCitizenPin_(req) {
  ensureSheetsAdmin_();
  const name = String(req.name || '').trim();
  const email = String(req.email || '').trim().toLowerCase();
  const phone = String(req.phone || '').trim();

  if (!name || !email || !phone) throw new Error('Nama, Email, dan No HP wajib diisi.');

  const quota = getQuotaConfig_();
  if (quota.usedQuota >= quota.totalQuota) {
    throw new Error('Mohon maaf, kuota pengaduan global sudah penuh (' + quota.usedQuota + '/' + quota.totalQuota + ').');
  }

  const ss = getSs_();
  const sheetPin = ss.getSheetByName(SHEET_PIN);
  const rows = sheetPin.getDataRange().getDisplayValues();

  let pin = '';
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0]).toLowerCase() === email) {
      pin = String(rows[i][3]);
      break;
    }
  }

  if (!pin) {
    pin = String(Math.floor(100000 + Math.random() * 900000));
    sheetPin.appendRow([email, name, phone, pin, DEFAULT_USER_QUOTA, 0, 'FALSE', new Date().toISOString()]);
  }

  try {
    MailApp.sendEmail(
      email,
      'PIN Pengaduan BLUD SPAM Nagekeo',
      'Halo ' + name + ',\n\nPIN Pengaduan Anda adalah: ' + pin + '\n\nAnda memiliki kuota pengaduan yang dapat digunakan. Jika kuota habis, Anda dapat mengajukan penambahan kuota melalui aplikasi.\n\nSalam,\nBLUD SPAM Nagekeo'
    );
  } catch (e) {}

  return { pin: pin };
}

function verifyCitizenPin_(req) {
  ensureSheetsAdmin_();
  const email = String(req.email || '').trim().toLowerCase();
  const pin = String(req.pin || '').trim();

  const ss = getSs_();
  const data = ss.getSheetByName(SHEET_PIN).getDataRange().getDisplayValues();

  for (let i = 1; i < data.length; i++) {
    if (String(data[i][0]).toLowerCase() === email && String(data[i][3]) === pin) {
      const total = Number(data[i][4]) || DEFAULT_USER_QUOTA;
      const used = Number(data[i][5]) || 0;
      const remaining = Math.max(0, total - used);

      if (remaining <= 0) {
        throw new Error('Kuota pengaduan Anda sudah habis. Silakan gunakan tombol Tambah Kuota untuk mengajukan permohonan ke Admin.');
      }

      return {
        name: data[i][1],
        phone: data[i][2],
        totalQuota: total,
        usedQuota: used,
        remainingQuota: remaining
      };
    }
  }
  throw new Error('Email atau PIN tidak valid.');
}

function submitCitizenComplaint_(req) {
  ensureSheetsAdmin_();
  const quota = getQuotaConfig_();
  if (quota.usedQuota >= quota.totalQuota) {
    throw new Error('Kuota pengaduan global sudah penuh.');
  }

  const email = String(req.email || '').trim().toLowerCase();
  const pin = String(req.pin || '').trim();
  const category = String(req.category || '').trim();
  const location = String(req.location || '').trim();
  const description = String(req.description || '').trim();
  const phone = String(req.phone || '').trim();

  if (!email || !pin || !category || !location || !description) {
    throw new Error('Semua kolom pengaduan wajib diisi.');
  }

  const ss = getSs_();
  const sheetPin = ss.getSheetByName(SHEET_PIN);
  const pinData = sheetPin.getDataRange().getDisplayValues();

  let userRow = -1;
  let citizenName = 'Warga';
  let userTotal = DEFAULT_USER_QUOTA;
  let userUsed = 0;

  for (let i = 1; i < pinData.length; i++) {
    if (String(pinData[i][0]).toLowerCase() === email && String(pinData[i][3]) === pin) {
      userRow = i + 1;
      citizenName = pinData[i][1];
      userTotal = Number(pinData[i][4]) || DEFAULT_USER_QUOTA;
      userUsed = Number(pinData[i][5]) || 0;
      break;
    }
  }

  if (userRow === -1) throw new Error('Autentikasi PIN gagal.');
  if (userUsed >= userTotal) throw new Error('Kuota pengaduan Anda sudah habis. Silakan ajukan penambahan kuota.');

  // Update kuota terpakai user
  sheetPin.getRange(userRow, 6).setValue(userUsed + 1);

  // Update kuota terpakai global
  const sheetQuota = ss.getSheetByName(SHEET_KUOTA);
  const currentUsed = Number(sheetQuota.getRange(2, 2).getValue()) || 0;
  sheetQuota.getRange(2, 2).setValue(currentUsed + 1);

  // Simpan Pengaduan
  const trackingId = 'SPAM-' + Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyMMdd') + '-' + Math.floor(100 + Math.random() * 900);
  const sheetComp = ss.getSheetByName(SHEET_PENGADUAN);
  sheetComp.appendRow([
    Utilities.getUuid(),
    trackingId,
    citizenName,
    email,
    phone,
    category,
    location,
    description,
    pin,
    'Menunggu',
    '',
    new Date().toISOString()
  ]);

  return { trackingId: trackingId, remainingQuota: userTotal - (userUsed + 1) };
}

function requestQuotaTopUp_(req) {
  ensureSheetsAdmin_();
  const email = String(req.email || '').trim().toLowerCase();
  const ss = getSs_();
  const sheetPin = ss.getSheetByName(SHEET_PIN);
  const rows = sheetPin.getDataRange().getDisplayValues();

  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0]).toLowerCase() === email) {
      sheetPin.getRange(i + 1, 7).setValue('TRUE'); // TopUpRequested = TRUE
      return { ok: true, message: 'Permohonan penambahan kuota berhasil dikirimkan ke Admin BLUD SPAM.' };
    }
  }
  throw new Error('Email tidak terdaftar.');
}

function trackComplaintByNumber_(req) {
  ensureSheetsAdmin_();
  const trackingId = String(req.trackingId || '').trim().toLowerCase();
  const rows = getSs_().getSheetByName(SHEET_PENGADUAN).getDataRange().getDisplayValues();

  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][1]).trim().toLowerCase() === trackingId) {
      return {
        trackingId: rows[i][1],
        citizenName: rows[i][2],
        category: rows[i][5],
        location: rows[i][6],
        description: rows[i][7],
        status: rows[i][9],
        adminNote: rows[i][10],
        createdAt: rows[i][11]
      };
    }
  }
  throw new Error('Nomor tracking pengaduan tidak ditemukan.');
}

function submitNewConnection_(req) {
  ensureSheetsAdmin_();
  const name = String(req.applicantName || '').trim();
  const phone = String(req.phone || '').trim();
  const address = String(req.address || '').trim();
  const buildingType = String(req.buildingType || 'Rumah Tinggal').trim();

  if (!name || !phone || !address) throw new Error('Nama, No HP, dan Alamat pemasangan wajib diisi.');

  const trackingId = 'SR-' + Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyMMdd') + '-' + Math.floor(100 + Math.random() * 900);
  getSs_().getSheetByName(SHEET_SAMBUNGAN).appendRow([
    Utilities.getUuid(),
    trackingId,
    name,
    phone,
    address,
    buildingType,
    'Menunggu Survey',
    'Permohonan diterima & diteruskan ke bagian teknik.',
    new Date().toISOString()
  ]);

  return { trackingId: trackingId };
}

function trackNewConnectionByNumber_(req) {
  ensureSheetsAdmin_();
  const trackingId = String(req.trackingId || '').trim().toLowerCase();
  const rows = getSs_().getSheetByName(SHEET_SAMBUNGAN).getDataRange().getDisplayValues();

  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][1]).trim().toLowerCase() === trackingId) {
      return {
        trackingId: rows[i][1],
        applicantName: rows[i][2],
        phone: rows[i][3],
        address: rows[i][4],
        buildingType: rows[i][5],
        status: rows[i][6],
        adminNote: rows[i][7],
        createdAt: rows[i][8]
      };
    }
  }
  throw new Error('Nomor tracking permohonan SR tidak ditemukan.');
}

function getBanners_() {
  ensureSheetsAdmin_();
  const rows = getSs_().getSheetByName(SHEET_BANNER).getDataRange().getDisplayValues();
  const list = [];
  for (let i = 1; i < rows.length; i++) {
    list.push({
      id: Number(rows[i][0]),
      title: rows[i][1],
      subtitle: rows[i][2],
      tag: rows[i][3],
      imageUrl: rows[i][4],
      detail: rows[i][5]
    });
  }
  return list;
}

function updateBanner_(req) {
  ensureSheetsAdmin_();
  const id = Number(req.id);
  const title = String(req.title || '');
  const subtitle = String(req.subtitle || '');
  const imageUrl = String(req.imageUrl || '');

  const sheet = getSs_().getSheetByName(SHEET_BANNER);
  const rows = sheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (Number(rows[i][0]) === id) {
      if (title) sheet.getRange(i + 1, 2).setValue(title);
      if (subtitle) sheet.getRange(i + 1, 3).setValue(subtitle);
      if (imageUrl) sheet.getRange(i + 1, 5).setValue(imageUrl);
      return { ok: true };
    }
  }
  throw new Error('Banner tidak ditemukan.');
}

function getWaterSchedule_() {
  ensureSheetsAdmin_();
  const rows = getSs_().getSheetByName(SHEET_JADWAL).getDataRange().getDisplayValues();
  const list = [];
  for (let i = 1; i < rows.length; i++) {
    list.push({
      areaName: rows[i][0],
      status: rows[i][1],
      pressure: rows[i][2],
      scheduleNote: rows[i][3]
    });
  }
  return list;
}

function adminLogin_(req) {
  const user = String(req.username || '').trim();
  const pass = String(req.password || '').trim();
  if (user === 'admin' && pass === 'admin@2026') return { ok: true, token: 'admin_session_valid' };
  throw new Error('Username atau password admin salah.');
}

function listAdminUsers_() {
  ensureSheetsAdmin_();
  const rows = getSs_().getSheetByName(SHEET_PIN).getDataRange().getDisplayValues();
  const list = [];
  for (let i = 1; i < rows.length; i++) {
    if (!rows[i][0]) continue;
    list.push({
      email: rows[i][0],
      name: rows[i][1],
      phone: rows[i][2],
      pin: rows[i][3],
      totalQuota: Number(rows[i][4]) || DEFAULT_USER_QUOTA,
      usedQuota: Number(rows[i][5]) || 0,
      topUpRequested: String(rows[i][6]).toUpperCase() === 'TRUE',
      createdAt: rows[i][7]
    });
  }
  return list;
}

function updateUserQuota_(req) {
  ensureSheetsAdmin_();
  const email = String(req.email || '').trim().toLowerCase();
  const newTotal = Number(req.totalQuota);
  const resetUsed = req.resetUsed === true;

  const sheet = getSs_().getSheetByName(SHEET_PIN);
  const rows = sheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0]).toLowerCase() === email) {
      sheet.getRange(i + 1, 5).setValue(newTotal);
      if (resetUsed) sheet.getRange(i + 1, 6).setValue(0);
      sheet.getRange(i + 1, 7).setValue('FALSE'); // Hapus status topup requested
      return { ok: true, message: 'Kuota user berhasil diperbarui.' };
    }
  }
  throw new Error('User tidak ditemukan.');
}

function listAdminComplaints_(req) {
  ensureSheetsAdmin_();
  const rows = getSs_().getSheetByName(SHEET_PENGADUAN).getDataRange().getDisplayValues();
  const list = [];
  for (let i = 1; i < rows.length; i++) {
    if (!rows[i][1]) continue;
    list.push({
      id: rows[i][0],
      trackingId: rows[i][1],
      citizenName: rows[i][2],
      citizenEmail: rows[i][3],
      phone: rows[i][4],
      category: rows[i][5],
      location: rows[i][6],
      description: rows[i][7],
      status: rows[i][9],
      adminNote: rows[i][10],
      createdAt: rows[i][11]
    });
  }
  return list.reverse();
}

function updateComplaintStatus_(req) {
  ensureSheetsAdmin_();
  const trackingId = String(req.trackingId || '').trim();
  const newStatus = String(req.status || '').trim();
  const note = String(req.adminNote || '').trim();

  const sheet = getSs_().getSheetByName(SHEET_PENGADUAN);
  const rows = sheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][1]).trim().toLowerCase() === trackingId.toLowerCase()) {
      sheet.getRange(i + 1, 10).setValue(newStatus);
      sheet.getRange(i + 1, 11).setValue(note);
      return { ok: true };
    }
  }
  throw new Error('Pengaduan tidak ditemukan.');
}

function listAdminConnections_(req) {
  ensureSheetsAdmin_();
  const rows = getSs_().getSheetByName(SHEET_SAMBUNGAN).getDataRange().getDisplayValues();
  const list = [];
  for (let i = 1; i < rows.length; i++) {
    if (!rows[i][1]) continue;
    list.push({
      id: rows[i][0],
      trackingId: rows[i][1],
      applicantName: rows[i][2],
      phone: rows[i][3],
      address: rows[i][4],
      buildingType: rows[i][5],
      status: rows[i][6],
      adminNote: rows[i][7],
      createdAt: rows[i][8]
    });
  }
  return list.reverse();
}

function updateConnectionStatus_(req) {
  ensureSheetsAdmin_();
  const trackingId = String(req.trackingId || '').trim();
  const newStatus = String(req.status || '').trim();
  const note = String(req.adminNote || '').trim();

  const sheet = getSs_().getSheetByName(SHEET_SAMBUNGAN);
  const rows = sheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][1]).trim().toLowerCase() === trackingId.toLowerCase()) {
      sheet.getRange(i + 1, 7).setValue(newStatus);
      sheet.getRange(i + 1, 8).setValue(note);
      return { ok: true };
    }
  }
  throw new Error('Permohonan SR tidak ditemukan.');
}

/* ===================== UTILITAS FORMAT ===================== */

function ensureSheetCustom_(spreadsheet, name, headers) {
  let sheet = spreadsheet.getSheetByName(name);
  if (!sheet) sheet = spreadsheet.insertSheet(name);
  if (sheet.getLastRow() === 0) {
    sheet.appendRow(headers);
    sheet.setFrozenRows(1);
    sheet.getRange(1, 1, 1, headers.length).setFontWeight('bold');
  }
}

function jsonOutput_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

/* ===================== DASHBOARD ADMIN WEB TEMPLATE ===================== */

function getAdminDashboardHtml_() {
  return `<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Admin Dashboard BLUD SPAM</title>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
<style>
:root{--pri:#0f766e;--pri-light:#14b8a6;--bg:#f8fafc;--tx:#0f172a;--mut:#64748b;--bd:#e2e8f0;--card:#fff}
*{box-sizing:border-box}body{margin:0;font-family:"Plus Jakarta Sans",sans-serif;background:var(--bg);color:var(--tx);font-size:14px}
header{background:linear-gradient(135deg,#0f766e,#14b8a6);color:#fff;padding:20px 28px;display:flex;justify-content:space-between;align-items:center;box-shadow:0 4px 12px rgba(15,118,110,.15)}
header h1{margin:0;font-size:20px;font-weight:800}
.container{max-width:1200px;margin:24px auto;padding:0 20px}
.nav{display:flex;gap:10px;margin-bottom:20px}
.nav button{background:#e2e8f0;color:#334155;border:0;padding:10px 18px;border-radius:12px;font:inherit;font-weight:700;cursor:pointer}
.nav button.active{background:var(--pri);color:#fff}
.card{background:var(--card);border:1px solid var(--bd);border-radius:16px;padding:20px;box-shadow:0 1px 3px rgba(0,0,0,.04);margin-bottom:20px}
table{width:100%;border-collapse:collapse;margin-top:10px}
th,td{padding:12px 14px;text-align:left;border-bottom:1px solid var(--bd);font-size:13px}
th{background:#f1f5f9;font-weight:700;color:var(--mut)}
tr:hover{background:#f8fafc}
.badge{padding:4px 10px;border-radius:99px;font-size:11px;font-weight:700;display:inline-block}
.b-ok{background:#dcfce7;color:#166534}.b-warn{background:#fef3c7;color:#92400e}.b-bad{background:#ffe4e6;color:#9f1239}
.btn{background:var(--pri);color:#fff;border:0;border-radius:8px;padding:6px 12px;font:inherit;font-size:12px;font-weight:700;cursor:pointer}
.btn:hover{filter:brightness(1.1)}
.hide{display:none}
</style>
</head>
<body>
<header>
  <div>
    <h1>BLUD SPAM Nagekeo - Admin Dashboard</h1>
    <div style="font-size:12px;opacity:.9">Integrasi Realtime Sheet & Aplikasi Android</div>
  </div>
  <button class="btn" onclick="location.reload()" style="background:rgba(255,255,255,.2)">Refresh Data</button>
</header>
<div class="container">
  <div class="nav">
    <button class="active" onclick="showTab('users', this)">👥 Manajemen Warga & Kuota</button>
    <button onclick="showTab('complaints', this)">📋 Laporan Pengaduan</button>
    <button onclick="showTab('connections', this)">🏠 Sambungan Rumah Baru (SR)</button>
  </div>

  <div id="tab-users" class="card">
    <h3 style="margin:0 0 10px">Daftar Warga & Status Kuota Pengaduan</h3>
    <p style="color:var(--mut);font-size:13px;margin:0 0 14px">Setiap user memiliki kuota tersendiri. Bila ada warga yang meminta tambahan kuota, status Top-Up akan berlabel kuning.</p>
    <div style="overflow-x:auto">
      <table id="tbl-users">
        <thead><tr><th>Nama Warga</th><th>Email</th><th>No HP</th><th>PIN</th><th>Kuota Terpakai / Total</th><th>Status Top-Up</th><th>Aksi</th></tr></thead>
        <tbody><tr><td colspan="7">Memuat data...</td></tr></tbody>
      </table>
    </div>
  </div>

  <div id="tab-complaints" class="card hide">
    <h3 style="margin:0 0 10px">Laporan Pengaduan Masyarakat</h3>
    <div style="overflow-x:auto">
      <table id="tbl-complaints">
        <thead><tr><th>Tracking ID</th><th>Pelapor</th><th>Kategori</th><th>Lokasi</th><th>Uraian</th><th>Status</th><th>Catatan</th><th>Aksi</th></tr></thead>
        <tbody><tr><td colspan="8">Memuat data...</td></tr></tbody>
      </table>
    </div>
  </div>

  <div id="tab-connections" class="card hide">
    <h3 style="margin:0 0 10px">Permohonan Sambungan Rumah Baru (SR)</h3>
    <div style="overflow-x:auto">
      <table id="tbl-connections">
        <thead><tr><th>Tracking ID</th><th>Pemohon</th><th>No HP</th><th>Alamat Pemasangan</th><th>Tipe Bangunan</th><th>Status</th><th>Catatan</th><th>Aksi</th></tr></thead>
        <tbody><tr><td colspan="8">Memuat data...</td></tr></tbody>
      </table>
    </div>
  </div>
</div>

<script>
function api(action, payload, cb) {
  fetch(location.href, {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify(Object.assign({action: action}, payload || {}))
  }).then(r => r.json()).then(res => {
    if (res.ok) cb(res.data);
    else alert('Error: ' + res.error);
  }).catch(e => alert('Koneksi gagal: ' + e.message));
}

function showTab(t, b) {
  document.querySelectorAll('.nav button').forEach(x => x.classList.remove('active'));
  b.classList.add('active');
  document.getElementById('tab-users').classList.add('hide');
  document.getElementById('tab-complaints').classList.add('hide');
  document.getElementById('tab-connections').classList.add('hide');
  document.getElementById('tab-' + t).classList.remove('hide');
  if (t === 'users') loadUsers();
  if (t === 'complaints') loadComplaints();
  if (t === 'connections') loadConnections();
}

function loadUsers() {
  api('listAdminUsers', {}, function(data) {
    var tb = document.querySelector('#tbl-users tbody');
    tb.innerHTML = data.map(function(u) {
      return '<tr>' +
        '<td><b>' + u.name + '</b></td>' +
        '<td>' + u.email + '</td>' +
        '<td>' + u.phone + '</td>' +
        '<td><code>' + u.pin + '</code></td>' +
        '<td><b>' + u.usedQuota + '</b> / ' + u.totalQuota + '</td>' +
        '<td>' + (u.topUpRequested ? '<span class="badge b-warn">Minta Tambah Kuota</span>' : '<span class="badge b-ok">Normal</span>') + '</td>' +
        '<td><button class="btn" onclick="editUserQuota(\x27' + u.email + '\x27, ' + u.totalQuota + ')">Atur Kuota</button></td>' +
      '</tr>';
    }).join('') || '<tr><td colspan="7">Belum ada warga terdaftar.</td></tr>';
  });
}

function editUserQuota(email, cur) {
  var q = prompt('Masukkan total kuota baru untuk ' + email + ':', cur);
  if (q !== null && !isNaN(q)) {
    var reset = confirm('Reset kuota terpakai kembali ke 0?');
    api('updateUserQuota', {email: email, totalQuota: Number(q), resetUsed: reset}, function() {
      alert('Kuota berhasil diperbarui!');
      loadUsers();
    });
  }
}

function loadComplaints() {
  api('listAdminComplaints', {}, function(data) {
    var tb = document.querySelector('#tbl-complaints tbody');
    tb.innerHTML = data.map(function(c) {
      return '<tr>' +
        '<td><b>' + c.trackingId + '</b></td>' +
        '<td>' + c.citizenName + '<br><small>' + c.phone + '</small></td>' +
        '<td>' + c.category + '</td>' +
        '<td>' + c.location + '</td>' +
        '<td>' + c.description + '</td>' +
        '<td><span class="badge ' + (c.status === 'Selesai' ? 'b-ok' : (c.status === 'Diproses' ? 'b-warn' : 'b-bad')) + '">' + c.status + '</span></td>' +
        '<td>' + (c.adminNote || '-') + '</td>' +
        '<td><button class="btn" onclick="editCompStatus(\x27' + c.trackingId + '\x27, \x27' + c.status + '\x27, \x27' + (c.adminNote || '') + '\x27)">Update</button></td>' +
      '</tr>';
    }).join('') || '<tr><td colspan="8">Belum ada pengaduan.</td></tr>';
  });
}

function editCompStatus(tid, st, note) {
  var s = prompt('Status baru (Menunggu / Diproses / Selesai / Ditolak):', st);
  if (!s) return;
  var n = prompt('Catatan / Tindak lanjut admin:', note);
  api('updateComplaintStatus', {trackingId: tid, status: s, adminNote: n || ''}, function() {
    alert('Pengaduan diperbarui!');
    loadComplaints();
  });
}

function loadConnections() {
  api('listAdminConnections', {}, function(data) {
    var tb = document.querySelector('#tbl-connections tbody');
    tb.innerHTML = data.map(function(s) {
      return '<tr>' +
        '<td><b>' + s.trackingId + '</b></td>' +
        '<td>' + s.applicantName + '</td>' +
        '<td>' + s.phone + '</td>' +
        '<td>' + s.address + '</td>' +
        '<td>' + s.buildingType + '</td>' +
        '<td><span class="badge b-warn">' + s.status + '</span></td>' +
        '<td>' + (s.adminNote || '-') + '</td>' +
        '<td><button class="btn" onclick="editConnStatus(\x27' + s.trackingId + '\x27, \x27' + s.status + '\x27, \x27' + (s.adminNote || '') + '\x27)">Update</button></td>' +
      '</tr>';
    }).join('') || '<tr><td colspan="8">Belum ada permohonan SR.</td></tr>';
  });
}

function editConnStatus(tid, st, note) {
  var s = prompt('Status baru (Menunggu Survey / Disetujui / Pemasangan / Selesai / Ditolak):', st);
  if (!s) return;
  var n = prompt('Catatan teknis admin:', note);
  api('updateConnectionStatus', {trackingId: tid, status: s, adminNote: n || ''}, function() {
    alert('Permohonan SR diperbarui!');
    loadConnections();
  });
}

loadUsers();
</script>
</body>
</html>`;
}
