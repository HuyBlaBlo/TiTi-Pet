package com.titipet.bus;

import com.titipet.dao.CaLamViecDAO;
import com.titipet.entity.NhanVien;
import com.titipet.entity.enums.VaiTro;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * BUS không biết Swing. Điểm kiểm tra chung cho nghiệp vụ cần "ca đang mở":
 * mọi chỗ bán hàng, thanh toán, đổi trả, chốt ca phải gọi {@link #yeuCauCaDangMo(String)}.
 * Luồng: mở ca -> CHO_DUYET_MO -> (Quản lý duyệt) DANG_MO | TU_CHOI_MO.
 */
public final class TrangThaiCaService {
    private final CaLamViecDAO dao = new CaLamViecDAO();

    public boolean daMoCa(NhanVien nv) throws SQLException {
        if (nv == null) return false;
        // Trang thai chung cua cua hang cho quan ly va tho Spa.
        // Thu ngan chi xem ca do chinh minh mo.
        boolean xemCaCuaHang = nv.getVaiTro() != VaiTro.THU_NGAN;
        return dao.coCaDangMo(nv.getMaNV(), xemCaCuaHang);
    }

    /**
     * Lý do nhân viên chưa được làm nghiệp vụ cần ca; rỗng nghĩa là ca của chính họ đang mở (đã duyệt).
     */
    public Optional<String> lyDoChanCa(String maNV) throws SQLException {
        if (maNV == null || maNV.isBlank())
            return Optional.of("Vui lòng đăng nhập.");
        if (dao.coCaDangMo(maNV, false)) return Optional.empty();
        CaLamViecDAO.TrangThaiCaMoiNhat ca = dao.layTrangThaiMoiNhat(maNV);
        if (ca == null) return Optional.of("Chưa mở ca làm việc.");
        return Optional.of(switch (ca.trangThai()) {
            case "CHO_DUYET_MO" -> "Ca đang chờ quản lý duyệt.";
            case "TU_CHOI_MO" -> "Yêu cầu mở ca bị từ chối"
                    + (ca.lyDoTuChoi() == null || ca.lyDoTuChoi().isBlank() ? "" : ": " + ca.lyDoTuChoi())
                    + ". Hãy gửi yêu cầu mở ca lại.";
            case "CHO_XAC_NHAN" -> "Ca đang chờ quản lý xác nhận kết ca.";
            default -> "Chưa mở ca làm việc.";
        });
    }

    /** Chặn nghiệp vụ cần ca đang mở nếu ca chưa được duyệt hoặc chưa mở. */
    public void yeuCauCaDangMo(String maNV) {
        try {
            Optional<String> loi = lyDoChanCa(maNV);
            if (loi.isPresent()) throw new IllegalStateException(loi.get());
        } catch (SQLException e) {
            throw new IllegalStateException("Không kiểm tra được trạng thái ca: " + e.getMessage(), e);
        }
    }

    /** Gửi yêu cầu mở ca (ở trạng thái chờ duyệt, chưa phải đang mở). */
    public String moCa(NhanVien nv, BigDecimal tienDauCa) {
        if (nv == null) {
            throw new IllegalArgumentException("Vui lòng đăng nhập.");
        }
        try {
            return dao.moCa(nv.getMaNV(), tienDauCa);
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể mở ca: " + e.getMessage(), e);
        }
    }

    public List<CaLamViecDAO.YeuCauMoCa> layYeuCauMoCaChoDuyet() {
        try {
            return dao.layYeuCauMoCaChoDuyet();
        } catch (SQLException e) {
            throw new IllegalStateException("Không tải được yêu cầu mở ca: " + e.getMessage(), e);
        }
    }

    /** Chỉ Quản lý được duyệt, và không được duyệt ca của chính mình. */
    public void duyetMoCa(String maNguoiDuyet, VaiTro vaiTro, String maCa, boolean dongY, String lyDo) {
        if (maNguoiDuyet == null || maNguoiDuyet.isBlank() || vaiTro != VaiTro.QUAN_LY)
            throw new IllegalStateException("Chỉ Quản lý được duyệt mở ca.");
        if (maCa == null || maCa.isBlank())
            throw new IllegalArgumentException("Chưa chọn yêu cầu mở ca.");
        if (!dongY && (lyDo == null || lyDo.isBlank()))
            throw new IllegalArgumentException("Vui lòng nhập lý do từ chối.");
        try {
            dao.duyetMoCa(maCa, maNguoiDuyet, dongY, lyDo == null ? null : lyDo.trim());
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }
}
