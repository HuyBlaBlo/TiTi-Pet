package com.titipet.tests;

import com.titipet.bus.KhachHangService;
import com.titipet.bus.LichHenService;
import com.titipet.bus.TiepNhanService;
import com.titipet.bus.TiepNhanSpaContext;
import com.titipet.bus.ThuCungService;
import com.titipet.entity.DichVuSpa;
import com.titipet.entity.KhachHang;
import com.titipet.entity.LichHen;
import com.titipet.entity.NhanVien;
import com.titipet.entity.ThuCung;
import com.titipet.entity.enums.LoaiThuCungApDung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Smoke test quy tắc đặt lịch / khách hàng / thú cưng, không cần SQL Server và không ghi dữ liệu. */
public final class DatLichKhachHangSmokeTest {
    public static void main(String[] args) throws Exception {
        LocalDateTime bayGio = LocalDate.of(2026, 12, 7).atTime(9, 0);

        // --- AC01: lịch hợp lệ ---
        LichHen tot = lichHopLe(bayGio.plusHours(2));
        LichHenService.kiemTraThongTinDatLich(tot, bayGio);

        // --- Giờ trong quá khứ / ngoài giờ nhận lịch ---
        phaiTuChoi(() -> LichHenService.kiemTraThongTinDatLich(lichHopLe(bayGio.minusMinutes(5)), bayGio));
        phaiTuChoi(() -> LichHenService.kiemTraThongTinDatLich(
                lichHopLe(bayGio.plusDays(1).withHour(21)), bayGio));

        // --- AC17: thú cưng không thuộc khách ---
        LichHen sai = lichHopLe(bayGio.plusHours(2));
        KhachHang khacChu = new KhachHang(); khacChu.setMaKH("KH999");
        sai.getThuCung().setChuNuoi(khacChu);
        phaiTuChoi(() -> LichHenService.kiemTraThongTinDatLich(sai, bayGio));

        // --- Thiếu khách / thú cưng / thợ ---
        LichHen thieuPet = lichHopLe(bayGio.plusHours(2)); thieuPet.setThuCung(null);
        phaiTuChoi(() -> LichHenService.kiemTraThongTinDatLich(thieuPet, bayGio));
        LichHen thieuTho = lichHopLe(bayGio.plusHours(2)); thieuTho.setThoSpa(null);
        phaiTuChoi(() -> LichHenService.kiemTraThongTinDatLich(thieuTho, bayGio));

        // --- AC06: SĐT sai định dạng bị từ chối trước khi chạm CSDL; thiếu họ tên cũng vậy ---
        KhachHangService khachHangService = new KhachHangService();
        phaiTuChoiException(() -> khachHangService.themKhachHang(new KhachHang(null, "Nguyen A", "12345", null, 0)));
        phaiTuChoiException(() -> khachHangService.themKhachHang(new KhachHang(null, "  ", "0908000001", null, 0)));

        // --- AC08: cân nặng chưa biết (0) được phép, số âm thì không ---
        ThuCungService thuCungService = new ThuCungService();
        ThuCung chuaBiet = new ThuCung(null, "Mimi", LoaiThuCungApDung.MEO, 0, null, null, khachCu());
        assertTrue(chuaBiet.isChuaBietCanNang());
        ThuCung am = new ThuCung(null, "Mimi", LoaiThuCungApDung.MEO, -1, null, null, khachCu());
        phaiTuChoiException(() -> thuCungService.themThuCung(am)); // âm: từ chối trước khi chạm CSDL

        // --- AC09: cân nặng thực tế không hợp lệ không được xác nhận tiếp nhận ---
        TiepNhanService tiepNhan = new TiepNhanService();
        LocalDateTime bd = bayGio;
        List<TiepNhanSpaContext.DichVuDaChon> dv = List.of(
                new TiepNhanSpaContext.DichVuDaChon("DV001", new BigDecimal("100000")));
        tiepNhan.xacNhanDuLieu(ctx(new BigDecimal("3.5"), bd, dv));
        phaiTuChoi(() -> tiepNhan.xacNhanDuLieu(ctx(BigDecimal.ZERO, bd, dv)));
        phaiTuChoi(() -> tiepNhan.xacNhanDuLieu(ctx(new BigDecimal("-1"), bd, dv)));
        phaiTuChoi(() -> tiepNhan.xacNhanDuLieu(ctx(null, bd, dv)));
        phaiTuChoi(() -> tiepNhan.xacNhanDuLieu(ctx(new BigDecimal("3.555"), bd, dv)));

        System.out.println("PASS: dat lich - thu cung thuoc khach - gio hen - SDT - can nang chua biet/thuc te");
    }

    private static KhachHang khachCu() {
        KhachHang kh = new KhachHang(); kh.setMaKH("KH001"); kh.setHoTen("Khach cu");
        return kh;
    }

    private static TiepNhanSpaContext ctx(BigDecimal canNang, LocalDateTime bd,
            List<TiepNhanSpaContext.DichVuDaChon> dv) {
        return new TiepNhanSpaContext("KH001", "TC001", null, "NV004", canNang, "Bình thường", "",
                bd, bd.plusMinutes(60), dv);
    }

    private static LichHen lichHopLe(LocalDateTime gio) {
        LichHen lich = new LichHen();
        KhachHang kh = khachCu();
        ThuCung tc = new ThuCung(); tc.setMaThuCung("TC001"); tc.setChuNuoi(kh);
        DichVuSpa dv = new DichVuSpa(); dv.setMaDichVu("DV001");
        NhanVien tho = new NhanVien(); tho.setMaNV("NV004");
        lich.setKhachHang(kh); lich.setThuCung(tc); lich.setDichVu(dv); lich.setThoSpa(tho);
        lich.setThoiGianHen(gio);
        return lich;
    }

    private static void phaiTuChoi(Runnable run) {
        try { run.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Thiếu validation nghiệp vụ");
    }

    private interface Thuc { void chay() throws Exception; }

    private static void phaiTuChoiException(Thuc thuc) {
        try { thuc.chay(); } catch (Exception expected) { return; }
        throw new AssertionError("Thiếu validation nghiệp vụ");
    }

    private static void assertTrue(boolean v) { if (!v) throw new AssertionError("Sai điều kiện"); }
}
