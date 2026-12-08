package com.titipet.bus;

import com.titipet.dao.ThongBaoDAO;
import com.titipet.entity.NhanVien;
import com.titipet.entity.enums.VaiTro;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tổng hợp số thông báo cho chuông trên thanh trên cùng.
 * Mỗi loại chỉ được đếm nếu vai trò hiện tại được vào màn hình xử lý loại đó
 * (theo {@link PhanQuyenManHinh}), để không báo việc mà người dùng không thể mở.
 */
public class ThongBaoService {
    private static final int SO_NGAY_CANH_BAO_HAN = 7; // giống TrangChuService

    /**
     * Một dòng trong danh sách thông báo.
     *
     * @param nhan       nội dung hiển thị
     * @param soLuong    số việc đang chờ (0 thì dòng không được hiện)
     * @param maManHinh  mã màn hình sẽ mở khi bấm (hằng số của MainFrame)
     */
    public record MucThongBao(String nhan, int soLuong, String maManHinh) {}

    private final ThongBaoDAO dao;

    public ThongBaoService() {
        this(new ThongBaoDAO());
    }

    public ThongBaoService(ThongBaoDAO dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    /**
     * Gom số thông báo theo từng loại. Gọi ngoài EDT vì có truy vấn SQL.
     * Một loại bị lỗi truy vấn thì ném lỗi ra ngoài để giao diện giữ số cũ.
     *
     * <ul>
     *   <li>Phiếu kết ca chờ duyệt: chỉ quản lý (người duyệt), mở màn Chốt ca.</li>
     *   <li>Sản phẩm cảnh báo kho: màn Kho.</li>
     *   <li>Lịch hẹn chờ tiếp nhận hôm nay: màn Lịch hẹn.</li>
     * </ul>
     * Đổi trả: hệ thống chưa có trạng thái "chờ xử lý" nên không có nguồn để đếm (luôn 0, không liệt kê).
     */
    public List<MucThongBao> layThongBao(NhanVien nhanVien) throws SQLException {
        VaiTro vaiTro = nhanVien.getVaiTro();
        LocalDate homNay = LocalDate.now();
        List<MucThongBao> ketQua = new ArrayList<>();
        if (vaiTro == VaiTro.QUAN_LY) {
            ketQua.add(new MucThongBao("Phiếu kết ca chờ duyệt",
                    dao.demPhieuKetCaChoDuyet(), "chot-ca"));
        }
        if (PhanQuyenManHinh.duocTruyCap(vaiTro, "kho")) {
            ketQua.add(new MucThongBao("Sản phẩm cảnh báo tồn kho / hạn dùng",
                    dao.demSanPhamCanhBaoKho(homNay, SO_NGAY_CANH_BAO_HAN), "kho"));
        }
        if (PhanQuyenManHinh.duocTruyCap(vaiTro, "lich-hen")) {
            ketQua.add(new MucThongBao("Lịch hẹn chờ tiếp nhận hôm nay",
                    dao.demLichHenChoTiepNhan(homNay), "lich-hen"));
        }
        return ketQua;
    }
}
