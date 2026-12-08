/*
 TiTi Pet - TEST SEED THONG NHAT (theo bao cao Nhom 06 v3)
 File 2/2: test_seed.sql. Chi chay SAU TiTiPet.sql (ban hop nhat), tren TiTiPetDB MOI/TRONG.
 Moc du lieu demo co dinh cho ngay 09/12/2026 (2026-12-09 11:30:00) gom du lich hen, ca mo, hoa don HD261209NNNN, doi tra, khach/thu cung NULL SDT & can nang.
 Doi chieu ma hoa don: HD + YYMMDD + 4 so thu tu theo NGAY LAP (vd HD2609140001).
 Cac bang danh muc va ma khac giu nguyen quy tac du an (bao cao khong mo ta format cu the).
 Ca lam viec co du trang thai duyet mo ca (NV008 cho duyet, NV009 bi tu choi). Cap nhat 63 hoa don, 5 hoa don DA_THANH_TOAN thuoc ca CA0015 dang mo de thu giao dien.
 Khong DROP/DELETE/UPDATE du lieu hien huu; tu choi neu database da co du lieu.
 Tai khoan: bcrypt demo, can doi mat khau truoc khi trien khai thuc te.
 Compatible with SQL Server 2012+ (SSMS/sqlcmd). TRANSACTION rollback neu sai.
*/
USE [TiTiPetDB];
GO
SET NOCOUNT ON;
SET QUOTED_IDENTIFIER ON; -- can cho filtered index UX_NhanVien_Email khi chay bang sqlcmd
SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRANSACTION;
    IF DB_NAME() <> N'TiTiPetDB'
    THROW 51031, N'Sai database, phai la TiTiPetDB.', 1;
IF OBJECT_ID(N'dbo.HoaDon',N'U') IS NULL OR OBJECT_ID(N'dbo.DoiTra',N'U') IS NULL
    OR COL_LENGTH(N'dbo.DichVuSpa', N'thoiLuongPhut') IS NULL
    OR COL_LENGTH(N'dbo.SanPham', N'giaNhap') IS NULL
    OR COL_LENGTH(N'dbo.NhanVien', N'email') IS NULL
    OR COL_LENGTH(N'dbo.ChiTietHoaDon_DichVu', N'maLichHen') IS NULL
    OR COL_LENGTH(N'dbo.ChiTietHoaDon_DichVu', N'trangThaiBanGiao') IS NULL
    OR COL_LENGTH(N'dbo.CaLamViec', N'maNVDuyetMo') IS NULL
    OR COL_LENGTH(N'dbo.CaLamViec', N'lyDoTuChoiMo') IS NULL
    OR COL_LENGTH(N'dbo.LichHen', N'soLanDoiLich') IS NULL
    OR OBJECT_ID(N'dbo.HoaDonLuuTru', N'U') IS NULL
    THROW 51032, N'Chua co schema day du. Chay TiTiPet.sql ban hop nhat truoc.', 1;
IF EXISTS (SELECT 1 FROM dbo.NhanVien) OR EXISTS (SELECT 1 FROM dbo.KhachHang)
    OR EXISTS (SELECT 1 FROM dbo.SanPham) OR EXISTS (SELECT 1 FROM dbo.HoaDon)
    OR EXISTS (SELECT 1 FROM dbo.LichHen)
    OR EXISTS (SELECT 1 FROM dbo.ThuCung)
    OR EXISTS (SELECT 1 FROM dbo.ThucAn)
    OR EXISTS (SELECT 1 FROM dbo.PhuKien)
    OR EXISTS (SELECT 1 FROM dbo.CaLamViec)
    OR EXISTS (SELECT 1 FROM dbo.PhieuKetCa)
    OR EXISTS (SELECT 1 FROM dbo.DoiTra)
    OR EXISTS (SELECT 1 FROM dbo.ChiTietHoaDon_SanPham)
    OR EXISTS (SELECT 1 FROM dbo.ChiTietHoaDon_DichVu)
    OR EXISTS (SELECT 1 FROM dbo.KhuyenMai)
    OR EXISTS (SELECT 1 FROM dbo.LichSuNhapKho)
    THROW 51033, N'Database da co du lieu. Hay backup va dung CSDL moi/trong; khong chen chong du lieu.', 1;
    -- Co dinh moc ngay demo day du cho 09/12/2026 (sang 11:30 -> ca mo 08:30, 5 hoa don HD261209NNNN, lich hen sang/chieu 09/12)
    DECLARE @ThoiDiemSeed DATETIME2(0) = CONVERT(DATETIME2(0), '2026-12-09T11:30:00');
    DECLARE @NgayGoc DATETIME2(0) = CONVERT(DATETIME2(0), '2026-12-09T00:00:00');

-- Nhan vien: tai khoan dang nhap bam BCrypt , mat khau (TitiPet@123)
    DECLARE @MatKhauChung NVARCHAR(255) = N'$2a$12$k1.sRajPzoFfGuthyDyTQulg4D8VMsLim7C.ayQmauH68SkzllIy2'

INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV001', 'NV001', @MatKhauChung, N'Nguyễn Thanh Hải', 'QUAN_LY', 1);
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong, email) VALUES ('NV002', 'NV002', @MatKhauChung, N'Trần Thị Minh Anh', 'THU_NGAN', 1, 'sprbehuy@gmail.com');
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV003', 'NV003', @MatKhauChung, N'Lê Quốc Bảo', 'THU_NGAN', 1);
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV004', 'NV004', @MatKhauChung, N'Phạm Thị Ngọc Hân', 'THO_SPA', 1);
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV005', 'NV005', @MatKhauChung, N'Võ Hoàng Nam', 'THO_SPA', 1);
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV006', 'NV006', @MatKhauChung, N'Đặng Thanh Trúc', 'THO_SPA', 1);
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV007', 'NV007', @MatKhauChung, N'Ngô Thị Khánh Linh', 'THU_NGAN', 0);
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV008', 'NV008', @MatKhauChung, N'Bùi Thị Thu Hà', 'THU_NGAN', 1);
INSERT dbo.NhanVien(maNV, tenDangNhap, matKhau, hoTen, vaiTro, dangHoatDong) VALUES ('NV009', 'NV009', @MatKhauChung, N'Đỗ Minh Khôi', 'THU_NGAN', 1);
    -- Khach hang: ten viet tu nhien, so dien thoai gia lap, nhieu hang thanh vien.
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0001', N'Nguyễn Thị Thanh Mai', '0908000001', 'THUONG', 15);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0002', N'Trần Quốc Tuấn', '0908000002', 'THUONG', 21);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0003', N'Lê Ngọc Anh', '0908000003', 'HANG_1', 29);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0004', N'Phạm Minh Đức', '0908000004', 'HANG_2', 19);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0005', N'Hoàng Thùy Linh', '0908000005', 'HANG_3', 33);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0006', N'Võ Thành Long', '0908000006', 'THUONG', 33);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0007', N'Bùi Thị Thu Hà', '0908000007', 'THUONG', 40);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0008', N'Đỗ Tuấn Kiệt', '0908000008', 'THUONG', 31);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0009', N'Nguyễn Khánh Vy', '0908000009', 'HANG_1', 38);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0010', N'Trương Minh Hiếu', '0908000010', 'HANG_2', 45);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0011', N'Lâm Bảo Ngọc', '0908000011', 'HANG_3', 52);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0012', N'Huỳnh Gia Hân', '0908000012', 'THUONG', 43);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0013', N'Đặng Thị Phương Thảo', '0908000013', 'THUONG', 50);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0014', N'Phan Hữu Phước', '0908000014', 'THUONG', 57);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0015', N'Mai Thị Yến Nhi', '0908000015', 'HANG_1', 64);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0016', N'Tạ Minh Khang', '0908000016', 'HANG_2', 55);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0017', N'Hồ Ngọc Trâm', '0908000017', 'HANG_3', 62);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0018', N'Nguyễn Quốc Huy', '0908000018', 'THUONG', 69);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0019', N'Lê Thanh Tâm', '0908000019', 'THUONG', 76);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0020', N'Trần Thị Mỹ Duyên', '0908000020', 'THUONG', 67);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0021', N'Phạm Hồng Nhung', '0908000021', 'HANG_1', 74);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0022', N'Vũ Thành Đạt', '0908000022', 'HANG_2', 81);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0023', N'Nguyễn Hoài Phong', '0908000023', 'HANG_3', 88);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0024', N'Đặng Bảo Châu', '0908000024', 'THUONG', 79);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0025', N'Võ Thị Minh Thư', '0908000025', 'THUONG', 86);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0026', N'Trương Văn Quân', '0908000026', 'THUONG', 93);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0027', N'Đỗ Mỹ Hạnh', '0908000027', 'HANG_1', 100);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0028', N'Bùi Đức Anh', '0908000028', 'HANG_2', 91);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0029', N'Phan Thị Ngọc Bích', '0908000029', 'HANG_3', 98);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0030', N'Nguyễn Tuấn Vũ', '0908000030', 'THUONG', 105);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0031', N'Lê Thị Thu Trang', '0908000031', 'THUONG', 112);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0032', N'Hoàng Minh Quang', '0908000032', 'THUONG', 103);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0033', N'Đào Thu Uyên', '0908000033', 'HANG_1', 110);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0034', N'Phạm Hương Giang', '0908000034', 'HANG_2', 117);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0035', N'Huỳnh Quang Minh', '0908000035', 'HANG_3', 124);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0036', N'Nguyễn Hà My', '0908000036', 'THUONG', 115);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0037', N'Lưu Quốc Khải', '0908000037', 'THUONG', 122);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0038', N'Hồ Thị Diệu Anh', '0908000038', 'THUONG', 129);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0039', N'Trần Gia Bảo', '0908000039', 'HANG_1', 136);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0040', N'Tô Phương Linh', '0908000040', 'HANG_2', 127);
-- Khach dat lich Spa qua Facebook/Zalo chua co SDT (kiem thu patch_spa_booking_flow_20261207)
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0041', N'Nguyễn Ngọc Trâm (FB)', NULL, 'THUONG', 0);
INSERT dbo.KhachHang(maKH, hoTen, soDienThoai, hangTV, diemTichLuy) VALUES ('KH0042', N'Trần Hoàng Phúc (Zalo)', NULL, 'THUONG', 0);
    -- Dich vu Spa theo loai thu cung, don gia va thoi luong phut.
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV001', N'Tắm sấy vệ sinh chó nhỏ', 140000, 0, 1, 'CHO', 60, 1);
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV002', N'Tắm sấy vệ sinh chó lớn', 230000, 0, 1, 'CHO', 90, 1);
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV003', N'Tắm vệ sinh mèo', 170000, 0, 1, 'MEO', 70, 1);
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV004', N'Cắt tỉa lông tạo kiểu', 280000, 0, 1, 'CA_HAI', 120, 1);
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV005', N'Cắt móng và vệ sinh tai', 65000, 0, 1, 'CA_HAI', 30, 1);
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV006', N'Gỡ rối và dưỡng lông', 120000, 0, 1, 'CA_HAI', 45, 1);
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV007', N'Tắm trị ve rận', 190000, 0, 1, 'CA_HAI', 75, 1);
INSERT dbo.DichVuSpa(maDichVu, tenDichVu, donGiaCoBan, thueSuat, giaDaBaoGomThue, loaiThuCungApDung, thoiLuongPhut, dangHoatDong) VALUES ('DV008', N'Chải lông và vệ sinh cơ bản', 90000, 0, 1, 'CA_HAI', 40, 1);
    -- San pham + loai con: thuc an co han su dung; phu kien co thong so.
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0001', N'Pate cho mèo vị cá ngừ 85g', 22000, 15000, 50, '8936410000014', 10, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0001', DATEADD(DAY, 180, CONVERT(DATE, @NgayGoc)), 0.085);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0002', N'Pate cho mèo vị gà 85g', 22000, 15000, 38, '8936410000021', 10, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0002', DATEADD(DAY, 120, CONVERT(DATE, @NgayGoc)), 0.085);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0003', N'Hạt SmartHeart cho chó trưởng thành 1kg', 98000, 66000, 35, '8936410000038', 7, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0003', DATEADD(DAY, 200, CONVERT(DATE, @NgayGoc)), 1);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0004', N'Hạt Royal Canin Mini Adult 2kg', 420000, 337000, 14, '8936410000045', 4, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0004', DATEADD(DAY, 150, CONVERT(DATE, @NgayGoc)), 2);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0005', N'Hạt mèo vị cá hồi 1,2kg', 149000, 105000, 33, '8936410000052', 8, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0005', DATEADD(DAY, 90, CONVERT(DATE, @NgayGoc)), 1.2);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0006', N'Súp thưởng cho mèo 15g', 9000, 5200, 80, '8936410000069', 15, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0006', DATEADD(DAY, 120, CONVERT(DATE, @NgayGoc)), 0.015);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0007', N'Bánh thưởng vị gà cho chó 100g', 35000, 23000, 24, '8936410000076', 5, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0007', DATEADD(DAY, 10, CONVERT(DATE, @NgayGoc)), 0.1);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0008', N'Sữa dinh dưỡng dành cho mèo 200ml', 28000, 17000, 12, '8936410000083', 5, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0008', DATEADD(DAY, 45, CONVERT(DATE, @NgayGoc)), 0.2);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0009', N'Hạt chó con 1kg', 105000, 72000, 4, '8936410000090', 6, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0009', DATEADD(DAY, 190, CONVERT(DATE, @NgayGoc)), 1);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0010', N'Pate thịt bò cho chó 400g', 42000, 28000, 28, '8936410000106', 5, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0010', DATEADD(DAY, 120, CONVERT(DATE, @NgayGoc)), 0.4);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0011', N'Bánh dinh dưỡng cho mèo 60g', 32000, 21000, 19, '8936410000113', 5, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0011', DATEADD(DAY, 75, CONVERT(DATE, @NgayGoc)), 0.06);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0012', N'Snack cá hồi sấy 50g', 52000, 36000, 11, '8936410000120', 5, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0012', DATEADD(DAY, 30, CONVERT(DATE, @NgayGoc)), 0.05);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0013', N'Thức ăn ướt vị cá biển 100g', 25000, 16000, 3, '8936410000137', 8, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0013', DATEADD(DAY, 5, CONVERT(DATE, @NgayGoc)), 0.1);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0014', N'Bánh thưởng phô mai cho chó 80g', 39000, 26000, 20, '8936410000144', 4, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0014', DATEADD(DAY, -2, CONVERT(DATE, @NgayGoc)), 0.08);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0015', N'Sữa bột cho thú cưng 400g', 175000, 128000, 9, '8936410000151', 3, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0015', DATEADD(DAY, 220, CONVERT(DATE, @NgayGoc)), 0.4);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0016', N'Pate cá hồi cho mèo 85g', 26000, 17000, 26, '8936410000168', 6, 0, 'THUC_AN', 1);
INSERT dbo.ThucAn(maSanPham, hanSuDung, trongLuong) VALUES ('SP0016', DATEADD(DAY, 160, CONVERT(DATE, @NgayGoc)), 0.085);
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0017', N'Dây dắt nylon phản quang 1,5m', 110000, 68000, 25, '8936410000175', 6, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0017', N'M', N'Đỏ', N'Nylon');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0018', N'Vòng cổ điều chỉnh size S', 85000, 50000, 16, '8936410000182', 5, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0018', N'S', N'Xanh navy', N'Vải dù');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0019', N'Vòng cổ chuông cho mèo', 49000, 28000, 35, '8936410000199', 8, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0019', N'S', N'Hồng', N'Da tổng hợp');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0020', N'Bát ăn inox chống trượt', 78000, 48000, 24, '8936410000205', 6, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0020', N'M', N'Bạc', N'Inox');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0021', N'Lược chải lông răng mịn', 69000, 41000, 12, '8936410000212', 5, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0021', N'M', N'Trắng', N'Nhựa');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0022', N'Đồ chơi bóng cao su', 45000, 26000, 31, '8936410000229', 6, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0022', N'M', N'Vàng', N'Cao su');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0023', N'Áo yếm thú cưng size M', 139000, 82000, 17, '8936410000236', 5, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0023', N'M', N'Xanh rêu', N'Cotton');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0024', N'Đệm ngủ lông mềm 50cm', 235000, 150000, 7, '8936410000243', 3, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0024', N'M', N'Xám', N'Bông');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0025', N'Khay vệ sinh cho mèo', 165000, 105000, 22, '8936410000250', 5, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0025', N'L', N'Nâu', N'Nhựa PP');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0026', N'Xẻng xúc cát vệ sinh', 22000, 11000, 40, '8936410000267', 8, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0026', N'S', N'Xanh', N'Nhựa PP');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0027', N'Balo vận chuyển thú cưng', 385000, 260000, 4, '8936410000274', 3, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0027', N'L', N'Đen', N'Vải Oxford');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0028', N'Bàn chải đánh răng cho thú cưng', 39000, 22000, 3, '8936410000281', 5, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0028', N'S', N'Trắng', N'Silicone');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0029', N'Giày bảo vệ chân thú cưng', 119000, 72000, 9, '8936410000298', 3, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0029', N'M', N'Xám', N'Cao su');
INSERT dbo.SanPham(maSanPham, tenSanPham, giaBan, giaNhap, soLuongTonKho, maVach, nguongCanhBaoTon, thueSuat, loaiSanPham, dangKinhDoanh) VALUES ('SP0030', N'Thảm vệ sinh 10 miếng', 65000, 42000, 30, '8936410000304', 6, 0, 'PHU_KIEN', 1);
INSERT dbo.PhuKien(maSanPham, kichThuoc, mauSac, chatLieu) VALUES ('SP0030', N'M', N'Trắng', N'Vải không dệt');
    -- Thu cung: 32 ho so, gan dung chu so huu theo khoa ngoai.
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0001', 'KH0001', N'Milo', 'MEO', 2.31, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0002', 'KH0002', N'Bông', 'CHO', 4.8, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0003', 'KH0003', N'Miu', 'MEO', 2.93, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0004', 'KH0004', N'Coco', 'CHO', 7.5, N'Lông hơi rối', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0005', 'KH0005', N'Bé Na', 'CHO', 8.85, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0006', 'KH0006', N'Mun', 'MEO', 3.86, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0007', 'KH0007', N'Bắp', 'CHO', 11.55, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0008', 'KH0008', N'Mochi', 'MEO', 4.48, N'Lông hơi rối', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0009', 'KH0009', N'Kem', 'CHO', 14.25, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0010', 'KH0010', N'Lucky', 'CHO', 15.6, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0011', 'KH0011', N'Su', 'MEO', 2.41, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0012', 'KH0012', N'Nâu', 'CHO', 18.3, N'Lông hơi rối', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0013', 'KH0013', N'Bin', 'MEO', 3.03, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0014', 'KH0014', N'Misa', 'CHO', 21.0, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0015', 'KH0015', N'Xoài', 'CHO', 3.35, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0016', 'KH0016', N'Tôm', 'MEO', 3.96, N'Lông hơi rối', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0017', 'KH0017', N'Simba', 'CHO', 6.05, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0018', 'KH0018', N'Gấu', 'MEO', 4.58, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0019', 'KH0019', N'Cún', 'CHO', 8.75, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0020', 'KH0020', N'Mướp', 'CHO', 10.1, N'Lông hơi rối', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0021', 'KH0021', N'Bơ', 'MEO', 2.51, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0022', 'KH0022', N'Lulu', 'CHO', 12.8, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0023', 'KH0023', N'Ki', 'MEO', 3.13, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0024', 'KH0024', N'Mimi', 'CHO', 15.5, N'Lông hơi rối', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0025', 'KH0025', N'Đậu', 'CHO', 16.85, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0026', 'KH0026', N'Bim', 'MEO', 4.06, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0027', 'KH0027', N'Cherry', 'CHO', 19.55, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0028', 'KH0028', N'Miu Miu', 'MEO', 4.68, N'Lông hơi rối', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0029', 'KH0029', N'Bé Bông', 'CHO', 3.25, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0030', 'KH0030', N'Nemo', 'CHO', 4.6, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0031', 'KH0031', N'Tít', 'MEO', 2.61, N'Lông bình thường', NULL);
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0032', 'KH0032', N'Mít', 'CHO', 7.3, N'Lông hơi rối', NULL);
-- Thu cung chua ro can nang luc dat lich (canNang = NULL, se cap nhat khi tiep nhan tai quay ngay 09/12/2026)
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0033', 'KH0041', N'Mochi', 'MEO', NULL, N'Lông dài, hơi rối vùng cổ', N'Khách đặt qua Facebook cho chiều 09/12/2026');
INSERT dbo.ThuCung(maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu) VALUES ('TC0034', 'KH0042', N'Bông', 'CHO', NULL, N'Lông xoăn dày', N'Khách đặt qua Zalo cho chiều 09/12/2026');
    -- Ca lam viec: 13 ca da chot, 1 ca cho duyet, 1 ca dang mo.
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0001', 'NV002', DATEADD(MINUTE, 480, DATEADD(DAY, -14, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -14, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -14, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0002', 'NV003', DATEADD(MINUTE, 480, DATEADD(DAY, -13, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -13, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -13, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0003', 'NV002', DATEADD(MINUTE, 480, DATEADD(DAY, -12, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -12, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -12, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0004', 'NV003', DATEADD(MINUTE, 480, DATEADD(DAY, -11, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -11, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -11, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0005', 'NV002', DATEADD(MINUTE, 480, DATEADD(DAY, -10, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -10, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -10, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0006', 'NV003', DATEADD(MINUTE, 480, DATEADD(DAY, -9, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -9, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -9, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0007', 'NV002', DATEADD(MINUTE, 480, DATEADD(DAY, -8, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -8, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -8, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0008', 'NV003', DATEADD(MINUTE, 480, DATEADD(DAY, -7, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -7, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -7, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0009', 'NV002', DATEADD(MINUTE, 480, DATEADD(DAY, -6, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -6, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -6, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0010', 'NV003', DATEADD(MINUTE, 480, DATEADD(DAY, -5, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -5, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -5, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0011', 'NV002', DATEADD(MINUTE, 480, DATEADD(DAY, -4, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -4, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -4, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0012', 'NV003', DATEADD(MINUTE, 480, DATEADD(DAY, -3, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -3, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -3, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0013', 'NV002', DATEADD(MINUTE, 480, DATEADD(DAY, -2, @NgayGoc)), DATEADD(MINUTE, 1080, DATEADD(DAY, -2, @NgayGoc)), 100000, 'DA_CHOT', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -2, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0014', 'NV003', DATEADD(MINUTE, 480, DATEADD(DAY, -1, @NgayGoc)), NULL, 100000, 'CHO_XAC_NHAN', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, 480, DATEADD(DAY, -1, @NgayGoc)));
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo) VALUES ('CA0015', 'NV002', DATEADD(MINUTE, -180, @ThoiDiemSeed), NULL, 100000, 'DANG_MO', N'Ca sáng - chiều tại cửa hàng', 'NV001', DATEADD(MINUTE, -180, @ThoiDiemSeed));

-- Yeu cau mo ca da xu ly / dang cho duyet (da dang thoi gian, trang thai, nguoi duyet).
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo, lyDoTuChoiMo) VALUES ('CA0016', 'NV003', DATEADD(MINUTE, 485, DATEADD(DAY, -20, @NgayGoc)), NULL, 50000, 'TU_CHOI_MO', N'Yêu cầu mở ca bị từ chối', 'NV001', DATEADD(MINUTE, 500, DATEADD(DAY, -20, @NgayGoc)), N'Chưa có lịch phân công ca cho ngày này');
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo, lyDoTuChoiMo) VALUES ('CA0017', 'NV002', DATEADD(MINUTE, 470, DATEADD(DAY, -15, @NgayGoc)), NULL, 80000, 'TU_CHOI_MO', N'Yêu cầu mở ca bị từ chối', 'NV001', DATEADD(MINUTE, 478, DATEADD(DAY, -15, @NgayGoc)), N'Tiền đầu ca chưa khớp quỹ, vui lòng kiểm đếm lại');
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo, lyDoTuChoiMo) VALUES ('CA0018', 'NV008', DATEADD(MINUTE, 780, DATEADD(DAY, -2, @NgayGoc)), NULL, 150000, 'TU_CHOI_MO', N'Yêu cầu mở ca bị từ chối', 'NV001', DATEADD(MINUTE, 795, DATEADD(DAY, -2, @NgayGoc)), N'Mở ca ngoài giờ được phân công');
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu, maNVDuyetMo, thoiGianDuyetMo, lyDoTuChoiMo) VALUES ('CA0019', 'NV009', DATEADD(MINUTE, 495, DATEADD(DAY, -1, @NgayGoc)), NULL, 120000, 'TU_CHOI_MO', N'Yêu cầu mở ca bị từ chối (có thể gửi lại)', 'NV001', DATEADD(MINUTE, 510, DATEADD(DAY, -1, @NgayGoc)), N'Số tiền đầu ca sai so với biên bản bàn giao');
INSERT dbo.CaLamViec(maCa, maNV, thoiGianBatDau, thoiGianKetThuc, tienDauCa, trangThai, ghiChu) VALUES ('CA0020', 'NV008', DATEADD(MINUTE, -15, @ThoiDiemSeed), NULL, 150000, 'CHO_DUYET_MO', N'Yêu cầu mở ca đang chờ Quản lý duyệt');
    -- Chuong trinh khuyen mai: co hieu luc theo thoi diem.
INSERT dbo.KhuyenMai(maKhuyenMai, tenChuongTrinh, ngayBatDau, ngayKetThuc, giamTram, trangThai, phamVi, maSanPhamApDung, maDichVuApDung) VALUES ('KM0001', N'Ưu đãi khách hàng mới 10%', DATEADD(DAY, -14, @NgayGoc), DATEADD(DAY, 60, @NgayGoc), 10, 1, 'TOAN_DON', NULL, NULL);
INSERT dbo.KhuyenMai(maKhuyenMai, tenChuongTrinh, ngayBatDau, ngayKetThuc, giamTram, trangThai, phamVi, maSanPhamApDung, maDichVuApDung) VALUES ('KM0002', N'Giảm 8% thức ăn cho thú cưng', DATEADD(DAY, -3, @NgayGoc), DATEADD(DAY, 22, @NgayGoc), 8, 1, 'THUC_AN', NULL, NULL);
INSERT dbo.KhuyenMai(maKhuyenMai, tenChuongTrinh, ngayBatDau, ngayKetThuc, giamTram, trangThai, phamVi, maSanPhamApDung, maDichVuApDung) VALUES ('KM0003', N'Chăm sóc Spa cuối tuần', DATEADD(DAY, -7, @NgayGoc), DATEADD(DAY, 40, @NgayGoc), 12, 1, 'DICH_VU', NULL, NULL);
INSERT dbo.KhuyenMai(maKhuyenMai, tenChuongTrinh, ngayBatDau, ngayKetThuc, giamTram, trangThai, phamVi, maSanPhamApDung, maDichVuApDung) VALUES ('KM0004', N'Ưu đãi khai trương tháng trước', DATEADD(DAY, -60, @NgayGoc), DATEADD(DAY, -15, @NgayGoc), 5, 0, 'TOAN_DON', NULL, NULL);
    -- Lich hen Spa: qua khu, hom nay, sap toi; co cho, da tiep nhan va huy.
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0001', DATEADD(MINUTE, 510, DATEADD(DAY, -3, @NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY, -3, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0011', 'TC0011', 'DV006', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0002', DATEADD(MINUTE, 605, DATEADD(DAY, -3, @NgayGoc)), DATEADD(MINUTE, 675, DATEADD(DAY, -3, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0018', 'TC0018', 'DV003', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0003', DATEADD(MINUTE, 700, DATEADD(DAY, -3, @NgayGoc)), DATEADD(MINUTE, 820, DATEADD(DAY, -3, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0025', 'TC0025', 'DV004', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0004', DATEADD(MINUTE, 795, DATEADD(DAY, -3, @NgayGoc)), DATEADD(MINUTE, 870, DATEADD(DAY, -3, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0032', 'TC0032', 'DV007', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0005', DATEADD(MINUTE, 890, DATEADD(DAY, -3, @NgayGoc)), DATEADD(MINUTE, 980, DATEADD(DAY, -3, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0007', 'TC0007', 'DV002', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0006', DATEADD(MINUTE, 985, DATEADD(DAY, -3, @NgayGoc)), DATEADD(MINUTE, 1030, DATEADD(DAY, -3, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0014', 'TC0014', 'DV006', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0007', DATEADD(MINUTE, 510, DATEADD(DAY, -2, @NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY, -2, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0021', 'TC0021', 'DV006', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0008', DATEADD(MINUTE, 605, DATEADD(DAY, -2, @NgayGoc)), DATEADD(MINUTE, 675, DATEADD(DAY, -2, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0028', 'TC0028', 'DV003', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0009', DATEADD(MINUTE, 700, DATEADD(DAY, -2, @NgayGoc)), DATEADD(MINUTE, 745, DATEADD(DAY, -2, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0003', 'TC0003', 'DV006', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0010', DATEADD(MINUTE, 795, DATEADD(DAY, -2, @NgayGoc)), DATEADD(MINUTE, 915, DATEADD(DAY, -2, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0010', 'TC0010', 'DV004', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0011', DATEADD(MINUTE, 890, DATEADD(DAY, -2, @NgayGoc)), DATEADD(MINUTE, 965, DATEADD(DAY, -2, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0017', 'TC0017', 'DV007', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0012', DATEADD(MINUTE, 985, DATEADD(DAY, -2, @NgayGoc)), DATEADD(MINUTE, 1075, DATEADD(DAY, -2, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0024', 'TC0024', 'DV002', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0013', DATEADD(MINUTE, 510, DATEADD(DAY, -1, @NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY, -1, @NgayGoc)), 'HUY', 'KH0031', 'TC0031', 'DV006', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0014', DATEADD(MINUTE, 605, DATEADD(DAY, -1, @NgayGoc)), DATEADD(MINUTE, 675, DATEADD(DAY, -1, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0006', 'TC0006', 'DV003', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0015', DATEADD(MINUTE, 700, DATEADD(DAY, -1, @NgayGoc)), DATEADD(MINUTE, 745, DATEADD(DAY, -1, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0013', 'TC0013', 'DV006', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0016', DATEADD(MINUTE, 795, DATEADD(DAY, -1, @NgayGoc)), DATEADD(MINUTE, 835, DATEADD(DAY, -1, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0020', 'TC0020', 'DV008', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0017', DATEADD(MINUTE, 890, DATEADD(DAY, -1, @NgayGoc)), DATEADD(MINUTE, 1010, DATEADD(DAY, -1, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0027', 'TC0027', 'DV004', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0018', DATEADD(MINUTE, 985, DATEADD(DAY, -1, @NgayGoc)), DATEADD(MINUTE, 1060, DATEADD(DAY, -1, @NgayGoc)), 'DA_TIEP_NHAN', 'KH0002', 'TC0002', 'DV007', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0019', DATEADD(MINUTE, 510, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 600, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0009', 'TC0009', 'DV002', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0020', DATEADD(MINUTE, 605, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 675, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0016', 'TC0016', 'DV003', 'NV005', NULL, 1);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0021', DATEADD(MINUTE, 700, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 745, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0023', 'TC0023', 'DV006', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0022', DATEADD(MINUTE, 795, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 825, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0030', 'TC0030', 'DV005', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0023', DATEADD(MINUTE, 890, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 930, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0005', 'TC0005', 'DV008', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0024', DATEADD(MINUTE, 985, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 1105, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0012', 'TC0012', 'DV004', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0025', DATEADD(MINUTE, 510, DATEADD(DAY, 1, @NgayGoc)), DATEADD(MINUTE, 585, DATEADD(DAY, 1, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0019', 'TC0019', 'DV007', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0026', DATEADD(MINUTE, 605, DATEADD(DAY, 1, @NgayGoc)), DATEADD(MINUTE, 675, DATEADD(DAY, 1, @NgayGoc)), 'HUY', 'KH0026', 'TC0026', 'DV003', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0027', DATEADD(MINUTE, 700, DATEADD(DAY, 1, @NgayGoc)), DATEADD(MINUTE, 745, DATEADD(DAY, 1, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0001', 'TC0001', 'DV006', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0028', DATEADD(MINUTE, 795, DATEADD(DAY, 1, @NgayGoc)), DATEADD(MINUTE, 865, DATEADD(DAY, 1, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0008', 'TC0008', 'DV003', 'NV004', NULL, 1);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0029', DATEADD(MINUTE, 890, DATEADD(DAY, 1, @NgayGoc)), DATEADD(MINUTE, 920, DATEADD(DAY, 1, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0015', 'TC0015', 'DV005', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0030', DATEADD(MINUTE, 985, DATEADD(DAY, 1, @NgayGoc)), DATEADD(MINUTE, 1025, DATEADD(DAY, 1, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0022', 'TC0022', 'DV008', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0031', DATEADD(MINUTE, 510, DATEADD(DAY, 2, @NgayGoc)), DATEADD(MINUTE, 630, DATEADD(DAY, 2, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0029', 'TC0029', 'DV004', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0032', DATEADD(MINUTE, 605, DATEADD(DAY, 2, @NgayGoc)), DATEADD(MINUTE, 680, DATEADD(DAY, 2, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0004', 'TC0004', 'DV007', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0033', DATEADD(MINUTE, 700, DATEADD(DAY, 2, @NgayGoc)), DATEADD(MINUTE, 745, DATEADD(DAY, 2, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0011', 'TC0011', 'DV006', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0034', DATEADD(MINUTE, 795, DATEADD(DAY, 2, @NgayGoc)), DATEADD(MINUTE, 865, DATEADD(DAY, 2, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0018', 'TC0018', 'DV003', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0035', DATEADD(MINUTE, 890, DATEADD(DAY, 2, @NgayGoc)), DATEADD(MINUTE, 950, DATEADD(DAY, 2, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0025', 'TC0025', 'DV001', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0036', DATEADD(MINUTE, 985, DATEADD(DAY, 2, @NgayGoc)), DATEADD(MINUTE, 1015, DATEADD(DAY, 2, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0032', 'TC0032', 'DV005', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0037', DATEADD(MINUTE, 510, DATEADD(DAY, 3, @NgayGoc)), DATEADD(MINUTE, 550, DATEADD(DAY, 3, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0007', 'TC0007', 'DV008', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0038', DATEADD(MINUTE, 605, DATEADD(DAY, 3, @NgayGoc)), DATEADD(MINUTE, 725, DATEADD(DAY, 3, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0014', 'TC0014', 'DV004', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0039', DATEADD(MINUTE, 700, DATEADD(DAY, 3, @NgayGoc)), DATEADD(MINUTE, 745, DATEADD(DAY, 3, @NgayGoc)), 'HUY', 'KH0021', 'TC0021', 'DV006', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0040', DATEADD(MINUTE, 795, DATEADD(DAY, 3, @NgayGoc)), DATEADD(MINUTE, 865, DATEADD(DAY, 3, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0028', 'TC0028', 'DV003', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0041', DATEADD(MINUTE, 890, DATEADD(DAY, 3, @NgayGoc)), DATEADD(MINUTE, 935, DATEADD(DAY, 3, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0003', 'TC0003', 'DV006', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0042', DATEADD(MINUTE, 985, DATEADD(DAY, 3, @NgayGoc)), DATEADD(MINUTE, 1045, DATEADD(DAY, 3, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0010', 'TC0010', 'DV001', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0043', DATEADD(MINUTE, 510, DATEADD(DAY, 4, @NgayGoc)), DATEADD(MINUTE, 540, DATEADD(DAY, 4, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0017', 'TC0017', 'DV005', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0044', DATEADD(MINUTE, 605, DATEADD(DAY, 4, @NgayGoc)), DATEADD(MINUTE, 645, DATEADD(DAY, 4, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0024', 'TC0024', 'DV008', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0045', DATEADD(MINUTE, 700, DATEADD(DAY, 4, @NgayGoc)), DATEADD(MINUTE, 745, DATEADD(DAY, 4, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0031', 'TC0031', 'DV006', 'NV006', N'Khách đặt lịch trước qua điện thoại', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0046', DATEADD(MINUTE, 795, DATEADD(DAY, 4, @NgayGoc)), DATEADD(MINUTE, 865, DATEADD(DAY, 4, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0006', 'TC0006', 'DV003', 'NV004', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0047', DATEADD(MINUTE, 890, DATEADD(DAY, 4, @NgayGoc)), DATEADD(MINUTE, 935, DATEADD(DAY, 4, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0013', 'TC0013', 'DV006', 'NV005', NULL, 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0048', DATEADD(MINUTE, 985, DATEADD(DAY, 4, @NgayGoc)), DATEADD(MINUTE, 1030, DATEADD(DAY, 4, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0020', 'TC0020', 'DV006', NULL, N'Khách đặt lịch trước qua điện thoại', 0);
-- Bo sung 2 lich hen chieu 09/12/2026 cho khach chua co SDT & thu cung chua ro can nang
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0049', DATEADD(MINUTE, 840, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 885, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0041', 'TC0033', 'DV006', 'NV006', N'Đặt qua Facebook - cần cân thực tế khi tiếp nhận 09/12', 0);
INSERT dbo.LichHen(maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu, soLanDoiLich) VALUES ('LH0050', DATEADD(MINUTE, 930, DATEADD(DAY, 0, @NgayGoc)), DATEADD(MINUTE, 990, DATEADD(DAY, 0, @NgayGoc)), 'CHO_TIEP_NHAN', 'KH0042', 'TC0034', 'DV001', NULL, N'Đặt qua Zalo - chưa chọn thợ Spa, cần cân khi đến 09/12', 0);
    -- Bang tham chieu ma hoa don: tao ma theo quy tac DUY NHAT cua bao cao
    -- HD + YYMMDD + 4 so tang dan TRONG MOI NGAY. Ngay theo ngayLap thuc te.
    -- Stt tang tu 0001 theo thoi diem lap; khong ghi ma gia 8 ky tu vao cac bang.
    DECLARE @MaHoaDonSeed TABLE (
        sttMau INT NOT NULL PRIMARY KEY,
        maMoi VARCHAR(12) NOT NULL UNIQUE,
        ngayLap DATETIME2(0) NOT NULL
    );
    INSERT INTO @MaHoaDonSeed(sttMau, maMoi, ngayLap)
    SELECT x.sttMau,
           'HD' + CONVERT(CHAR(6), x.ngayLap, 12) +
           RIGHT('0000' + CONVERT(VARCHAR(4), ROW_NUMBER() OVER (
               PARTITION BY CONVERT(DATE, x.ngayLap)
               ORDER BY x.ngayLap, x.sttMau
           )), 4),
           x.ngayLap
    FROM (VALUES
        (1, DATEADD(MINUTE,547,DATEADD(DAY,-14,@NgayGoc))),
        (2, DATEADD(MINUTE,664,DATEADD(DAY,-14,@NgayGoc))),
        (3, DATEADD(MINUTE,781,DATEADD(DAY,-14,@NgayGoc))),
        (4, DATEADD(MINUTE,898,DATEADD(DAY,-14,@NgayGoc))),
        (5, DATEADD(MINUTE,540,DATEADD(DAY,-13,@NgayGoc))),
        (6, DATEADD(MINUTE,657,DATEADD(DAY,-13,@NgayGoc))),
        (7, DATEADD(MINUTE,774,DATEADD(DAY,-13,@NgayGoc))),
        (8, DATEADD(MINUTE,891,DATEADD(DAY,-13,@NgayGoc))),
        (9, DATEADD(MINUTE,568,DATEADD(DAY,-12,@NgayGoc))),
        (10, DATEADD(MINUTE,650,DATEADD(DAY,-12,@NgayGoc))),
        (11, DATEADD(MINUTE,767,DATEADD(DAY,-12,@NgayGoc))),
        (12, DATEADD(MINUTE,884,DATEADD(DAY,-12,@NgayGoc))),
        (13, DATEADD(MINUTE,561,DATEADD(DAY,-11,@NgayGoc))),
        (14, DATEADD(MINUTE,678,DATEADD(DAY,-11,@NgayGoc))),
        (15, DATEADD(MINUTE,760,DATEADD(DAY,-11,@NgayGoc))),
        (16, DATEADD(MINUTE,877,DATEADD(DAY,-11,@NgayGoc))),
        (17, DATEADD(MINUTE,554,DATEADD(DAY,-10,@NgayGoc))),
        (18, DATEADD(MINUTE,671,DATEADD(DAY,-10,@NgayGoc))),
        (19, DATEADD(MINUTE,788,DATEADD(DAY,-10,@NgayGoc))),
        (20, DATEADD(MINUTE,870,DATEADD(DAY,-10,@NgayGoc))),
        (21, DATEADD(MINUTE,547,DATEADD(DAY,-9,@NgayGoc))),
        (22, DATEADD(MINUTE,664,DATEADD(DAY,-9,@NgayGoc))),
        (23, DATEADD(MINUTE,781,DATEADD(DAY,-9,@NgayGoc))),
        (24, DATEADD(MINUTE,898,DATEADD(DAY,-9,@NgayGoc))),
        (25, DATEADD(MINUTE,540,DATEADD(DAY,-8,@NgayGoc))),
        (26, DATEADD(MINUTE,657,DATEADD(DAY,-8,@NgayGoc))),
        (27, DATEADD(MINUTE,774,DATEADD(DAY,-8,@NgayGoc))),
        (28, DATEADD(MINUTE,891,DATEADD(DAY,-8,@NgayGoc))),
        (29, DATEADD(MINUTE,568,DATEADD(DAY,-7,@NgayGoc))),
        (30, DATEADD(MINUTE,650,DATEADD(DAY,-7,@NgayGoc))),
        (31, DATEADD(MINUTE,767,DATEADD(DAY,-7,@NgayGoc))),
        (32, DATEADD(MINUTE,884,DATEADD(DAY,-7,@NgayGoc))),
        (33, DATEADD(MINUTE,561,DATEADD(DAY,-6,@NgayGoc))),
        (34, DATEADD(MINUTE,678,DATEADD(DAY,-6,@NgayGoc))),
        (35, DATEADD(MINUTE,760,DATEADD(DAY,-6,@NgayGoc))),
        (36, DATEADD(MINUTE,877,DATEADD(DAY,-6,@NgayGoc))),
        (37, DATEADD(MINUTE,554,DATEADD(DAY,-5,@NgayGoc))),
        (38, DATEADD(MINUTE,671,DATEADD(DAY,-5,@NgayGoc))),
        (39, DATEADD(MINUTE,788,DATEADD(DAY,-5,@NgayGoc))),
        (40, DATEADD(MINUTE,870,DATEADD(DAY,-5,@NgayGoc))),
        (41, DATEADD(MINUTE,547,DATEADD(DAY,-4,@NgayGoc))),
        (42, DATEADD(MINUTE,664,DATEADD(DAY,-4,@NgayGoc))),
        (43, DATEADD(MINUTE,781,DATEADD(DAY,-4,@NgayGoc))),
        (44, DATEADD(MINUTE,898,DATEADD(DAY,-4,@NgayGoc))),
        (45, DATEADD(MINUTE,540,DATEADD(DAY,-3,@NgayGoc))),
        (46, DATEADD(MINUTE,657,DATEADD(DAY,-3,@NgayGoc))),
        (47, DATEADD(MINUTE,774,DATEADD(DAY,-3,@NgayGoc))),
        (48, DATEADD(MINUTE,891,DATEADD(DAY,-3,@NgayGoc))),
        (49, DATEADD(MINUTE,568,DATEADD(DAY,-2,@NgayGoc))),
        (50, DATEADD(MINUTE,650,DATEADD(DAY,-2,@NgayGoc))),
        (51, DATEADD(MINUTE,767,DATEADD(DAY,-2,@NgayGoc))),
        (52, DATEADD(MINUTE,884,DATEADD(DAY,-2,@NgayGoc))),
        (53, DATEADD(MINUTE,561,DATEADD(DAY,-1,@NgayGoc))),
        (54, DATEADD(MINUTE,678,DATEADD(DAY,-1,@NgayGoc))),
        (55, DATEADD(MINUTE,760,DATEADD(DAY,-1,@NgayGoc))),
        (56, DATEADD(MINUTE,877,DATEADD(DAY,-1,@NgayGoc))),
        (57, DATEADD(MINUTE,-140,@ThoiDiemSeed)),
        (58, DATEADD(MINUTE,-120,@ThoiDiemSeed)),
        (59, DATEADD(MINUTE,-110,@ThoiDiemSeed)),
        (60, DATEADD(MINUTE,-45,@ThoiDiemSeed)),
        (61, DATEADD(MINUTE,-85,@ThoiDiemSeed)),
        (62, DATEADD(MINUTE,-60,@ThoiDiemSeed)),
        (63, DATEADD(MINUTE,-25,@ThoiDiemSeed))
    ) AS x(sttMau, ngayLap);
    IF EXISTS (SELECT 1 FROM @MaHoaDonSeed WHERE ngayLap > @ThoiDiemSeed)
        THROW 51042, N'Du lieu ngayLap tuong lai, khong dung voi bao cao.', 1;

    -- Hoa don da thanh toan theo nhieu ngay, nhieu kenh; tien sau giam khop dong chi tiet.
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 1), DATEADD(MINUTE,547,DATEADD(DAY,-14,@NgayGoc)), 'KH0013', 'NV002', 'CA0001', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 52000, 0, 0, 0, 0, 0, 52000, 1, 52000, 0, 52000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 2), DATEADD(MINUTE,664,DATEADD(DAY,-14,@NgayGoc)), 'KH0018', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000002', 'QUA_SAN', 'DA_THANH_TOAN', 235000, 0, 0, 0, 0, 0, 235000, 4, 235000, 0, 235000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 3), DATEADD(MINUTE,781,DATEADD(DAY,-14,@NgayGoc)), 'KH0023', 'NV002', 'CA0001', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 149000, 120000, 0, 13450, 0, 0, 255550, 5, 255550, 0, 255550);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 4), DATEADD(MINUTE,898,DATEADD(DAY,-14,@NgayGoc)), 'KH0028', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000004', 'QUA_SAN', 'DA_THANH_TOAN', 110000, 0, 0, 4400, 0, 0, 105600, 2, 105600, 0, 105600);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 5), DATEADD(MINUTE,540,DATEADD(DAY,-13,@NgayGoc)), 'KH0033', 'NV003', 'CA0002', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 39000, 0, 0, 1170, 0, 0, 37830, 0, 37830, 0, 37830);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 6), DATEADD(MINUTE,657,DATEADD(DAY,-13,@NgayGoc)), 'KH0038', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000006', 'QUA_SAN', 'DA_THANH_TOAN', 105000, 0, 0, 0, 0, 0, 105000, 2, 105000, 0, 105000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 7), DATEADD(MINUTE,774,DATEADD(DAY,-13,@NgayGoc)), 'KH0003', 'NV003', 'CA0002', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 138000, 280000, 0, 12540, 0, 0, 405460, 8, 405460, 0, 405460);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 8), DATEADD(MINUTE,891,DATEADD(DAY,-13,@NgayGoc)), 'KH0008', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000008', 'QUA_SAN', 'DA_THANH_TOAN', 22000, 0, 0, 0, 0, 0, 22000, 0, 22000, 0, 22000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 9), DATEADD(MINUTE,568,DATEADD(DAY,-12,@NgayGoc)), 'KH0013', 'NV002', 'CA0003', 'KM0001', 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 25000, 120000, 14500, 0, 0, 0, 130500, 0, 130500, 0, 130500);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 10), DATEADD(MINUTE,650,DATEADD(DAY,-12,@NgayGoc)), 'KH0018', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000010', 'QUA_SAN', 'DA_THANH_TOAN', 165000, 0, 0, 0, 0, 0, 165000, 3, 165000, 0, 165000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 11), DATEADD(MINUTE,767,DATEADD(DAY,-12,@NgayGoc)), 'KH0023', 'NV002', 'CA0003', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 9000, 0, 0, 450, 0, 0, 8550, 0, 8550, 0, 8550);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 12), DATEADD(MINUTE,884,DATEADD(DAY,-12,@NgayGoc)), 'KH0028', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000012', 'QUA_SAN', 'DA_THANH_TOAN', 85000, 0, 0, 3400, 0, 0, 81600, 1, 81600, 0, 81600);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 13), DATEADD(MINUTE,561,DATEADD(DAY,-11,@NgayGoc)), 'KH0033', 'NV003', 'CA0004', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 119000, 0, 0, 3570, 0, 0, 115430, 2, 115430, 0, 115430);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 14), DATEADD(MINUTE,678,DATEADD(DAY,-11,@NgayGoc)), 'KH0038', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000014', 'QUA_SAN', 'DA_THANH_TOAN', 84000, 0, 0, 0, 0, 0, 84000, 1, 84000, 0, 84000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 15), DATEADD(MINUTE,760,DATEADD(DAY,-11,@NgayGoc)), 'KH0003', 'NV003', 'CA0004', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 45000, 120000, 0, 4950, 0, 0, 160050, 3, 160050, 0, 160050);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 16), DATEADD(MINUTE,877,DATEADD(DAY,-11,@NgayGoc)), 'KH0008', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000016', 'QUA_SAN', 'DA_THANH_TOAN', 98000, 0, 0, 0, 0, 0, 98000, 1, 98000, 0, 98000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 17), DATEADD(MINUTE,554,DATEADD(DAY,-10,@NgayGoc)), 'KH0013', 'NV002', 'CA0005', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 175000, 0, 0, 0, 2, 2000, 173000, 0, 175000, 0, 173000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 18), DATEADD(MINUTE,671,DATEADD(DAY,-10,@NgayGoc)), 'KH0018', 'NV002', NULL, 'KM0001', 'TIKTOK', 'TTK20260000018', 'QUA_SAN', 'DA_THANH_TOAN', 22000, 0, 2200, 0, 0, 0, 19800, 0, 19800, 0, 19800);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 19), DATEADD(MINUTE,788,DATEADD(DAY,-10,@NgayGoc)), 'KH0023', 'NV002', 'CA0005', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 35000, 0, 0, 1750, 0, 0, 33250, 0, 33250, 0, 33250);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 20), DATEADD(MINUTE,870,DATEADD(DAY,-10,@NgayGoc)), 'KH0028', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000020', 'QUA_SAN', 'DA_THANH_TOAN', 49000, 0, 0, 1960, 0, 0, 47040, 0, 47040, 0, 47040);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 21), DATEADD(MINUTE,547,DATEADD(DAY,-9,@NgayGoc)), 'KH0004', 'NV003', 'CA0006', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 130000, 140000, 0, 10800, 0, 0, 259200, 5, 259200, 0, 259200);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 22), DATEADD(MINUTE,664,DATEADD(DAY,-9,@NgayGoc)), 'KH0038', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000022', 'QUA_SAN', 'DA_THANH_TOAN', 32000, 0, 0, 0, 0, 0, 32000, 0, 32000, 0, 32000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 23), DATEADD(MINUTE,781,DATEADD(DAY,-9,@NgayGoc)), 'KH0003', 'NV003', 'CA0006', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 139000, 0, 0, 4170, 0, 0, 134830, 2, 134830, 0, 134830);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 24), DATEADD(MINUTE,898,DATEADD(DAY,-9,@NgayGoc)), 'KH0008', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000024', 'QUA_SAN', 'DA_THANH_TOAN', 420000, 0, 0, 0, 0, 0, 420000, 8, 420000, 0, 420000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 25), DATEADD(MINUTE,540,DATEADD(DAY,-8,@NgayGoc)), 'KH0013', 'NV002', 'CA0007', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 26000, 0, 0, 0, 0, 0, 26000, 0, 26000, 0, 26000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 26), DATEADD(MINUTE,657,DATEADD(DAY,-8,@NgayGoc)), 'KH0018', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000026', 'QUA_SAN', 'DA_THANH_TOAN', 385000, 0, 0, 0, 0, 0, 385000, 7, 385000, 0, 385000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 27), DATEADD(MINUTE,774,DATEADD(DAY,-8,@NgayGoc)), 'KH0023', 'NV002', 'CA0007', 'KM0001', 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 28000, 120000, 14800, 0, 0, 0, 133200, 0, 133200, 0, 133200);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 28), DATEADD(MINUTE,891,DATEADD(DAY,-8,@NgayGoc)), 'KH0028', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000028', 'QUA_SAN', 'DA_THANH_TOAN', 156000, 0, 0, 6240, 0, 0, 149760, 2, 149760, 0, 149760);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 29), DATEADD(MINUTE,568,DATEADD(DAY,-7,@NgayGoc)), 'KH0033', 'NV003', 'CA0008', NULL, 'TAI_QUAY', NULL, NULL, 'HUY', 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 30), DATEADD(MINUTE,650,DATEADD(DAY,-7,@NgayGoc)), 'KH0038', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000030', 'QUA_SAN', 'DA_THANH_TOAN', 52000, 0, 0, 0, 0, 0, 52000, 1, 52000, 0, 52000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 31), DATEADD(MINUTE,767,DATEADD(DAY,-7,@NgayGoc)), 'KH0003', 'NV003', 'CA0008', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 235000, 0, 0, 7050, 0, 0, 227950, 4, 227950, 0, 227950);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 32), DATEADD(MINUTE,884,DATEADD(DAY,-7,@NgayGoc)), 'KH0008', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000032', 'QUA_SAN', 'DA_THANH_TOAN', 149000, 0, 0, 0, 0, 0, 149000, 2, 149000, 0, 149000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 33), DATEADD(MINUTE,561,DATEADD(DAY,-6,@NgayGoc)), 'KH0013', 'NV002', 'CA0009', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 110000, 120000, 0, 0, 0, 0, 230000, 4, 230000, 0, 230000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 34), DATEADD(MINUTE,678,DATEADD(DAY,-6,@NgayGoc)), 'KH0018', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000034', 'QUA_SAN', 'DA_THANH_TOAN', 39000, 0, 0, 0, 2, 2000, 37000, 0, 39000, 0, 37000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 35), DATEADD(MINUTE,760,DATEADD(DAY,-6,@NgayGoc)), 'KH0023', 'NV002', 'CA0009', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 210000, 90000, 0, 15000, 0, 0, 285000, 5, 285000, 0, 285000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 36), DATEADD(MINUTE,877,DATEADD(DAY,-6,@NgayGoc)), 'KH0028', 'NV002', NULL, 'KM0001', 'TIKTOK', 'TTK20260000036', 'QUA_SAN', 'DA_THANH_TOAN', 69000, 0, 6900, 0, 0, 0, 62100, 0, 62100, 0, 62100);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 37), DATEADD(MINUTE,554,DATEADD(DAY,-5,@NgayGoc)), 'KH0033', 'NV003', 'CA0010', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 22000, 0, 0, 660, 0, 0, 21340, 0, 21340, 0, 21340);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 38), DATEADD(MINUTE,671,DATEADD(DAY,-5,@NgayGoc)), 'KH0038', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000038', 'QUA_SAN', 'DA_THANH_TOAN', 25000, 0, 0, 0, 0, 0, 25000, 0, 25000, 0, 25000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 39), DATEADD(MINUTE,788,DATEADD(DAY,-5,@NgayGoc)), 'KH0003', 'NV003', 'CA0010', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 165000, 120000, 0, 8550, 0, 0, 276450, 5, 276450, 0, 276450);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 40), DATEADD(MINUTE,870,DATEADD(DAY,-5,@NgayGoc)), 'KH0008', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000040', 'QUA_SAN', 'DA_THANH_TOAN', 9000, 0, 0, 0, 0, 0, 9000, 0, 9000, 0, 9000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 41), DATEADD(MINUTE,547,DATEADD(DAY,-4,@NgayGoc)), 'KH0013', 'NV002', 'CA0011', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 85000, 0, 0, 0, 0, 0, 85000, 1, 85000, 0, 85000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 42), DATEADD(MINUTE,664,DATEADD(DAY,-4,@NgayGoc)), 'KH0018', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000042', 'QUA_SAN', 'DA_THANH_TOAN', 238000, 0, 0, 0, 0, 0, 238000, 4, 238000, 0, 238000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 43), DATEADD(MINUTE,781,DATEADD(DAY,-4,@NgayGoc)), 'KH0023', 'NV002', 'CA0011', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 42000, 0, 0, 2100, 0, 0, 39900, 0, 39900, 0, 39900);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 44), DATEADD(MINUTE,898,DATEADD(DAY,-4,@NgayGoc)), 'KH0028', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000044', 'QUA_SAN', 'DA_THANH_TOAN', 45000, 0, 0, 1800, 0, 0, 43200, 0, 43200, 0, 43200);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 45), DATEADD(MINUTE,540,DATEADD(DAY,-3,@NgayGoc)), 'KH0012', 'NV003', 'CA0012', 'KM0001', 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 98000, 65000, 16300, 0, 0, 0, 146700, 0, 146700, 0, 146700);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 46), DATEADD(MINUTE,657,DATEADD(DAY,-3,@NgayGoc)), 'KH0038', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000046', 'QUA_SAN', 'DA_THANH_TOAN', 175000, 0, 0, 0, 0, 0, 175000, 3, 175000, 0, 175000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 47), DATEADD(MINUTE,774,DATEADD(DAY,-3,@NgayGoc)), 'KH0003', 'NV003', 'CA0012', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 22000, 0, 0, 660, 0, 0, 21340, 0, 21340, 0, 21340);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 48), DATEADD(MINUTE,891,DATEADD(DAY,-3,@NgayGoc)), 'KH0008', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000048', 'QUA_SAN', 'DA_THANH_TOAN', 35000, 0, 0, 0, 0, 0, 35000, 0, 35000, 0, 35000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 49), DATEADD(MINUTE,568,DATEADD(DAY,-2,@NgayGoc)), 'KH0013', 'NV002', 'CA0013', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 98000, 280000, 0, 0, 0, 0, 378000, 7, 378000, 0, 378000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 50), DATEADD(MINUTE,650,DATEADD(DAY,-2,@NgayGoc)), 'KH0018', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000050', 'QUA_SAN', 'DA_THANH_TOAN', 65000, 0, 0, 0, 0, 0, 65000, 1, 65000, 0, 65000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 51), DATEADD(MINUTE,767,DATEADD(DAY,-2,@NgayGoc)), 'KH0023', 'NV002', 'CA0013', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 32000, 120000, 0, 0, 2, 2000, 150000, 0, 152000, 0, 150000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 52), DATEADD(MINUTE,884,DATEADD(DAY,-2,@NgayGoc)), 'KH0028', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000052', 'QUA_SAN', 'DA_THANH_TOAN', 139000, 0, 0, 5560, 0, 0, 133440, 2, 133440, 0, 133440);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 53), DATEADD(MINUTE,561,DATEADD(DAY,-1,@NgayGoc)), 'KH0033', 'NV003', 'CA0014', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 420000, 0, 0, 12600, 0, 0, 407400, 8, 407400, 0, 407400);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 54), DATEADD(MINUTE,678,DATEADD(DAY,-1,@NgayGoc)), 'KH0038', 'NV003', NULL, 'KM0001', 'TIKTOK', 'TTK20260000054', 'QUA_SAN', 'DA_THANH_TOAN', 26000, 0, 2600, 0, 0, 0, 23400, 0, 23400, 0, 23400);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 55), DATEADD(MINUTE,760,DATEADD(DAY,-1,@NgayGoc)), 'KH0003', 'NV003', 'CA0014', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 385000, 0, 0, 11550, 0, 0, 373450, 7, 373450, 0, 373450);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 56), DATEADD(MINUTE,877,DATEADD(DAY,-1,@NgayGoc)), 'KH0008', 'NV003', NULL, NULL, 'TIKTOK', 'TTK20260000056', 'QUA_SAN', 'DA_THANH_TOAN', 56000, 0, 0, 0, 0, 0, 56000, 1, 56000, 0, 56000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 57), DATEADD(MINUTE,-140,@ThoiDiemSeed), 'KH0013', 'NV002', 'CA0015', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 78000, 120000, 0, 0, 0, 0, 198000, 3, 198000, 0, 198000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 58), DATEADD(MINUTE,-120,@ThoiDiemSeed), 'KH0018', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000058', NULL, 'HUY', 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 59), DATEADD(MINUTE,-110,@ThoiDiemSeed), 'KH0023', 'NV002', 'CA0015', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 52000, 0, 0, 2600, 0, 0, 49400, 0, 49400, 0, 49400);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 60), DATEADD(MINUTE,-45,@ThoiDiemSeed), 'KH0028', 'NV002', NULL, NULL, 'TIKTOK', 'TTK20260000060', NULL, 'CHO_THANH_TOAN', 235000, 0, 0, 9400, 0, 0, 225600, 0, 225600, 0, 225600);
    -- Them 3 hoa don ban tai quay vao ca CA0015 dang mo: tong cong 5 hoa don trong ca.
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 61), DATEADD(MINUTE,-85,@ThoiDiemSeed), 'KH0001', 'NV002', 'CA0015', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 78000, 0, 0, 0, 0, 0, 78000, 1, 78000, 0, 78000);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 62), DATEADD(MINUTE,-60,@ThoiDiemSeed), 'KH0003', 'NV002', 'CA0015', NULL, 'TAI_QUAY', NULL, 'CHUYEN_KHOAN', 'DA_THANH_TOAN', 90000, 0, 0, 2700, 0, 0, 87300, 1, 87300, 0, 87300);
INSERT dbo.HoaDon(maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai, nguonDon, maDonKenh, phuongThucThanhToan, trangThai, tongTienHang, tongTienSpa, tienGiamKM, tienGiamHangTV, soDiemSuDung, tienGiamDiem, tienPhaiThu, soDiemDuocTich, tongTienTruocThue, tongTienThue, tongTien) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 63), DATEADD(MINUTE,-25,@ThoiDiemSeed), 'KH0005', 'NV002', 'CA0015', NULL, 'TAI_QUAY', NULL, 'TIEN_MAT', 'DA_THANH_TOAN', 385000, 0, 0, 19250, 0, 0, 365750, 7, 365750, 0, 365750);
    -- Chi tiet hang va dich vu (chi tinh tren hoa don tai thoi diem lap).
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 1), 'SP0012', 1, 52000, 0, 1, 0, 52000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 2), 'SP0024', 1, 235000, 0, 1, 0, 235000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 3), 'SP0005', 1, 149000, 0, 1, 7450, 141550, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 4), 'SP0017', 1, 110000, 0, 1, 4400, 105600, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 5), 'SP0028', 1, 39000, 0, 1, 1170, 37830, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 6), 'SP0009', 1, 105000, 0, 1, 0, 105000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 7), 'SP0021', 2, 69000, 0, 1, 4140, 133860, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 8), 'SP0002', 1, 22000, 0, 1, 0, 22000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 9), 'SP0013', 1, 25000, 0, 1, 2500, 22500, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 10), 'SP0025', 1, 165000, 0, 1, 0, 165000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 11), 'SP0006', 1, 9000, 0, 1, 450, 8550, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 12), 'SP0018', 1, 85000, 0, 1, 3400, 81600, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 13), 'SP0029', 1, 119000, 0, 1, 3570, 115430, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 14), 'SP0010', 2, 42000, 0, 1, 0, 84000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 15), 'SP0022', 1, 45000, 0, 1, 1350, 43650, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 16), 'SP0003', 1, 98000, 0, 1, 0, 98000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 17), 'SP0015', 1, 175000, 0, 1, 0, 175000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 18), 'SP0026', 1, 22000, 0, 1, 2200, 19800, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 19), 'SP0007', 1, 35000, 0, 1, 1750, 33250, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 20), 'SP0019', 1, 49000, 0, 1, 1960, 47040, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 21), 'SP0030', 2, 65000, 0, 1, 5200, 124800, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 22), 'SP0011', 1, 32000, 0, 1, 0, 32000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 23), 'SP0023', 1, 139000, 0, 1, 4170, 134830, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 24), 'SP0004', 1, 420000, 0, 1, 0, 420000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 25), 'SP0016', 1, 26000, 0, 1, 0, 26000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 26), 'SP0027', 1, 385000, 0, 1, 0, 385000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 27), 'SP0008', 1, 28000, 0, 1, 2800, 25200, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 28), 'SP0020', 2, 78000, 0, 1, 6240, 149760, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 30), 'SP0012', 1, 52000, 0, 1, 0, 52000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 31), 'SP0024', 1, 235000, 0, 1, 7050, 227950, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 32), 'SP0005', 1, 149000, 0, 1, 0, 149000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 33), 'SP0017', 1, 110000, 0, 1, 0, 110000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 34), 'SP0028', 1, 39000, 0, 1, 0, 39000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 35), 'SP0009', 2, 105000, 0, 1, 10500, 199500, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 36), 'SP0021', 1, 69000, 0, 1, 6900, 62100, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 37), 'SP0002', 1, 22000, 0, 1, 660, 21340, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 38), 'SP0013', 1, 25000, 0, 1, 0, 25000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 39), 'SP0025', 1, 165000, 0, 1, 4950, 160050, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 40), 'SP0006', 1, 9000, 0, 1, 0, 9000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 41), 'SP0018', 1, 85000, 0, 1, 0, 85000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 42), 'SP0029', 2, 119000, 0, 1, 0, 238000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 43), 'SP0010', 1, 42000, 0, 1, 2100, 39900, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 44), 'SP0022', 1, 45000, 0, 1, 1800, 43200, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 45), 'SP0003', 1, 98000, 0, 1, 9800, 88200, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 46), 'SP0015', 1, 175000, 0, 1, 0, 175000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 47), 'SP0026', 1, 22000, 0, 1, 660, 21340, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 48), 'SP0007', 1, 35000, 0, 1, 0, 35000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 49), 'SP0019', 2, 49000, 0, 1, 0, 98000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 50), 'SP0030', 1, 65000, 0, 1, 0, 65000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 51), 'SP0011', 1, 32000, 0, 1, 0, 32000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 52), 'SP0023', 1, 139000, 0, 1, 5560, 133440, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 53), 'SP0004', 1, 420000, 0, 1, 12600, 407400, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 54), 'SP0016', 1, 26000, 0, 1, 2600, 23400, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 55), 'SP0027', 1, 385000, 0, 1, 11550, 373450, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 56), 'SP0008', 2, 28000, 0, 1, 0, 56000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 57), 'SP0020', 1, 78000, 0, 1, 0, 78000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 59), 'SP0012', 1, 52000, 0, 1, 2600, 49400, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 60), 'SP0024', 1, 235000, 0, 1, 9400, 225600, 0);
    -- Chi tiet san pham cua 3 hoa don moi; khong trung PK (maHoaDon, maSanPham).
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 61), 'SP0020', 1, 78000, 0, 1, 0, 78000, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 62), 'SP0022', 2, 45000, 0, 1, 2700, 87300, 0);
INSERT dbo.ChiTietHoaDon_SanPham(maHoaDon, maSanPham, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 63), 'SP0027', 1, 385000, 0, 1, 19250, 365750, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 3), 'DV006', 'TC0023', 'NV004', 'HOAN_THANH', 1, 120000, 0, 1, 6000, 114000, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 7), 'DV004', 'TC0003', 'NV005', 'HOAN_THANH', 1, 280000, 0, 1, 8400, 271600, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 9), 'DV006', 'TC0013', 'NV004', 'HOAN_THANH', 1, 120000, 0, 1, 12000, 108000, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 15), 'DV006', 'TC0003', 'NV004', 'HOAN_THANH', 1, 120000, 0, 1, 3600, 116400, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 21), 'DV001', 'TC0004', 'NV004', 'HOAN_THANH', 1, 140000, 0, 1, 5600, 134400, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 27), 'DV006', 'TC0023', 'NV004', 'HOAN_THANH', 1, 120000, 0, 1, 12000, 108000, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 33), 'DV006', 'TC0013', 'NV004', 'HOAN_THANH', 1, 120000, 0, 1, 0, 120000, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 35), 'DV008', 'TC0023', 'NV006', 'HOAN_THANH', 1, 90000, 0, 1, 4500, 85500, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 39), 'DV006', 'TC0003', 'NV004', 'HOAN_THANH', 1, 120000, 0, 1, 3600, 116400, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 45), 'DV005', 'TC0012', 'NV004', 'HOAN_THANH', 1, 65000, 0, 1, 6500, 58500, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 49), 'DV004', 'TC0013', 'NV005', 'HOAN_THANH', 1, 280000, 0, 1, 0, 280000, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 51), 'DV006', 'TC0023', 'NV004', 'HOAN_THANH', 1, 120000, 0, 1, 0, 120000, 0);
INSERT dbo.ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung, maNVThoSpa, trangThaiThucHien, soLuong, donGia, thueSuat, giaDaBaoGomThue, tienGiamPhanBo, tienTruocThue, tienThue) VALUES ((SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 57), 'DV006', 'TC0013', 'NV004', 'DANG_LAM', 1, 120000, 0, 1, 0, 120000, 0);
INSERT dbo.DoiTra(maDoiTra, maHoaDon, maSanPhamCu, maSanPhamMoi, maNV, chenhLech, ngayDoi, ghiChu, loaiXuLy, tienHoan, maCa, maHoaDonDieuChinh, phuongThucXuLy, soLuongXuLy) VALUES ('DT0001', (SELECT maMoi FROM @MaHoaDonSeed WHERE sttMau = 61), 'SP0020', 'SP0023', 'NV002', 61000, DATEADD(MINUTE,-75,@ThoiDiemSeed), N'Đổi bát inox sang áo yếm cùng ngày, còn nguyên tem; khách trả thêm phần chênh lệch', 'DOI', 0, 'CA0015', NULL, 'TIEN_MAT', 1);
    -- Phieu ket ca: tien thuc dem khop doanh thu tien mat va quy dau ca.
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0001', 'NV002', 'CA0001', 100000, 152000, 255550, 407550, DATEADD(MINUTE, 1095, DATEADD(DAY,-14,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-14,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0002', 'NV003', 'CA0002', 100000, 543290, 0, 543290, DATEADD(MINUTE, 1095, DATEADD(DAY,-13,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-13,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0003', 'NV002', 'CA0003', 100000, 108550, 130500, 239050, DATEADD(MINUTE, 1095, DATEADD(DAY,-12,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-12,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0004', 'NV003', 'CA0004', 100000, 215430, 160050, 375480, DATEADD(MINUTE, 1095, DATEADD(DAY,-11,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-11,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0005', 'NV002', 'CA0005', 100000, 306250, 0, 306250, DATEADD(MINUTE, 1095, DATEADD(DAY,-10,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-10,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0006', 'NV003', 'CA0006', 100000, 234830, 259200, 494030, DATEADD(MINUTE, 1095, DATEADD(DAY,-9,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-9,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0007', 'NV002', 'CA0007', 100000, 126000, 133200, 259200, DATEADD(MINUTE, 1095, DATEADD(DAY,-8,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-8,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0008', 'NV003', 'CA0008', 100000, 327950, 0, 327950, DATEADD(MINUTE, 1095, DATEADD(DAY,-7,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-7,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0009', 'NV002', 'CA0009', 100000, 385000, 230000, 615000, DATEADD(MINUTE, 1095, DATEADD(DAY,-6,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-6,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0010', 'NV003', 'CA0010', 100000, 121340, 276450, 397790, DATEADD(MINUTE, 1095, DATEADD(DAY,-5,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-5,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0011', 'NV002', 'CA0011', 100000, 224900, 0, 224900, DATEADD(MINUTE, 1095, DATEADD(DAY,-4,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-4,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0012', 'NV003', 'CA0012', 100000, 121340, 146700, 268040, DATEADD(MINUTE, 1095, DATEADD(DAY,-3,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-3,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0013', 'NV002', 'CA0013', 100000, 478000, 150000, 628000, DATEADD(MINUTE, 1095, DATEADD(DAY,-2,@NgayGoc)), 'DA_DUYET', 'NV001', DATEADD(MINUTE, 1120, DATEADD(DAY,-2,@NgayGoc)));
INSERT dbo.PhieuKetCa(maPhieu, maNV, maCa, soTienBanDauCa, tienMat, tienCK, tongTienKetCa, ngayLapPhieu, trangThaiDuyet, maNVQuanLyDuyet, ngayDuyet) VALUES ('PKC0014', 'NV003', 'CA0014', 100000, 880850, 0, 880850, DATEADD(MINUTE, 1095, DATEADD(DAY,-1,@NgayGoc)), 'CHO_DUYET', NULL, NULL);
    -- Lich su nhap kho, ghi nhan gia va ngay; so ton hien tai da duoc cap nhat.
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0001', 51, 15000, DATEADD(DAY,180,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-21,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0002', 60, 15000, DATEADD(DAY,120,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-22,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0003', 36, 66000, DATEADD(DAY,200,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-23,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0004', 19, 337000, DATEADD(DAY,150,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-24,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0005', 40, 105000, DATEADD(DAY,90,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-25,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0006', 97, 5200, DATEADD(DAY,120,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-26,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0007', 39, 23000, DATEADD(DAY,10,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-27,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0008', 16, 17000, DATEADD(DAY,45,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-20,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0009', 19, 72000, DATEADD(DAY,190,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-21,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0010', 41, 28000, DATEADD(DAY,120,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-22,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0011', 39, 21000, DATEADD(DAY,75,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-23,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0012', 15, 36000, DATEADD(DAY,30,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-24,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0013', 15, 16000, DATEADD(DAY,5,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-25,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0014', 36, 26000, DATEADD(DAY,-2,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-26,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0015', 15, 128000, DATEADD(DAY,220,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-27,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0016', 39, 17000, DATEADD(DAY,160,CONVERT(DATE,@NgayGoc)), DATEADD(MINUTE, 555, DATEADD(DAY,-20,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0017', 44, 68000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-21,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0018', 31, 50000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-22,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0019', 53, 28000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-23,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0020', 44, 48000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-24,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0021', 19, 41000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-25,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0022', 54, 26000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-26,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0023', 27, 82000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-27,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0024', 24, 150000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-20,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0025', 39, 105000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-21,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0026', 45, 11000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-22,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0027', 18, 260000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-23,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0028', 15, 22000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-24,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0029', 15, 72000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-25,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
INSERT dbo.LichSuNhapKho(maSanPham, soLuongNhap, giaNhap, hanSuDungMoi, ngayNhap, ghiChu) VALUES ('SP0030', 41, 42000, NULL, DATEADD(MINUTE, 555, DATEADD(DAY,-26,@NgayGoc)), N'Nhập hàng định kỳ từ nhà cung cấp');
    -- Doi chieu tong chi tiet sau thue. Diem doi thuong tru SAU khi
    -- cong chi tiet; khong tru lai o tung dong de tranh tinh hai lan.
    -- Phai thu = tong dong san pham + tong dong Spa - tien giam diem.
    IF EXISTS (
        SELECT 1
        FROM dbo.HoaDon h
        OUTER APPLY (SELECT COALESCE(SUM(x.tienSauThue), 0) AS tong
                     FROM dbo.ChiTietHoaDon_SanPham x WHERE x.maHoaDon = h.maHoaDon) sp
        OUTER APPLY (SELECT COALESCE(SUM(x.tienSauThue), 0) AS tong
                     FROM dbo.ChiTietHoaDon_DichVu x WHERE x.maHoaDon = h.maHoaDon) dv
        WHERE sp.tong + dv.tong - h.tienGiamDiem <> h.tienPhaiThu
    )
        THROW 51034, N'Chi tiet hoa don sau thue tru diem khong khop tien phai thu; da rollback.', 1;
    IF EXISTS (
        SELECT 1 FROM dbo.ChiTietHoaDon_DichVu d
        JOIN dbo.HoaDon h ON h.maHoaDon = d.maHoaDon
        JOIN dbo.ThuCung tc ON tc.maThuCung = d.maThuCung
        WHERE tc.maKH <> h.maKH
    )
        THROW 51035, N'Thu cung tren hoa don khong thuoc dung khach hang; da rollback.', 1;
    IF EXISTS (
        SELECT 1 FROM dbo.HoaDon
        WHERE LEN(maHoaDon) <> 12
           OR maHoaDon NOT LIKE 'HD[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'
           OR SUBSTRING(maHoaDon, 3, 6) <> CONVERT(CHAR(6), ngayLap, 12)
           OR ngayLap > @ThoiDiemSeed
    ) THROW 51043, N'Sai mau HD + YYMMDD + 4 chu so, hoac ngay lap sau thoi diem seed.', 1;

    -- Rang buoc du lieu HOA DON: doi chieu chi tiet, uu dai, diem, ca va trang thai.
    IF EXISTS (
        SELECT 1 FROM dbo.HoaDon h
        OUTER APPLY (SELECT COALESCE(SUM(x.soLuong * x.donGia),0) AS gross,
                            COALESCE(SUM(x.tienGiamPhanBo),0) AS giam,
                            COALESCE(SUM(x.tienTruocThue + x.tienThue),0) AS sauThue
                     FROM dbo.ChiTietHoaDon_SanPham x WHERE x.maHoaDon = h.maHoaDon) sp
        OUTER APPLY (SELECT COALESCE(SUM(x.donGia),0) AS gross,
                            COALESCE(SUM(x.tienGiamPhanBo),0) AS giam,
                            COALESCE(SUM(x.tienTruocThue + x.tienThue),0) AS sauThue
                     FROM dbo.ChiTietHoaDon_DichVu x WHERE x.maHoaDon = h.maHoaDon) dv
        WHERE h.tongTienHang <> sp.gross OR h.tongTienSpa <> dv.gross
           OR (h.tienGiamKM + h.tienGiamHangTV) <> (sp.giam + dv.giam)
           OR h.tienPhaiThu <> (sp.sauThue + dv.sauThue - h.tienGiamDiem)
           OR h.tongTien <> h.tienPhaiThu
           OR h.tongTienTruocThue + h.tongTienThue - h.tienGiamDiem <> h.tongTien
           OR h.soDiemSuDung * 1000 <> h.tienGiamDiem
    )
        THROW 51036, N'Test seed: HoaDon khong khop so tien/chi tiet/diem; da rollback.', 1;

    IF EXISTS (
        SELECT 1 FROM dbo.HoaDon h
        LEFT JOIN dbo.CaLamViec ca ON ca.maCa = h.maCa
        WHERE (h.trangThai='DA_THANH_TOAN' AND h.phuongThucThanhToan IS NULL)
           OR (h.trangThai<>'DA_THANH_TOAN' AND (h.soDiemDuocTich<>0 OR h.phuongThucThanhToan IS NOT NULL))
           OR (h.maKhuyenMai IS NOT NULL AND
               (h.soDiemDuocTich<>0 OR h.soDiemSuDung<>0 OR h.tienGiamHangTV<>0))
           OR (h.soDiemSuDung>0 AND h.soDiemDuocTich<>0)
           OR (h.nguonDon='TAI_QUAY' AND (h.maCa IS NULL OR h.maDonKenh IS NOT NULL))
           OR (h.nguonDon<>'TAI_QUAY' AND (h.maDonKenh IS NULL OR h.maCa IS NOT NULL))
           OR (h.maCa IS NOT NULL AND (ca.maNV<>h.maNV OR h.ngayLap < ca.thoiGianBatDau
                OR (ca.thoiGianKetThuc IS NOT NULL AND h.ngayLap > ca.thoiGianKetThuc)))
           OR (h.trangThai='DA_THANH_TOAN' AND h.maKhuyenMai IS NULL AND h.soDiemSuDung=0
                AND h.soDiemDuocTich<>FLOOR(h.tienPhaiThu / 50000.0))
           OR (h.trangThai='HUY' AND (h.tongTienHang<>0 OR h.tongTienSpa<>0 OR h.tienPhaiThu<>0))
    )
        THROW 51037, N'Test seed: sai ca/trang thai/kenh thanh toan/chinh sach diem; da rollback.', 1;

    IF EXISTS (
        SELECT 1 FROM dbo.DoiTra dt
        JOIN dbo.HoaDon h ON h.maHoaDon=dt.maHoaDon
        JOIN dbo.ChiTietHoaDon_SanPham ct ON ct.maHoaDon=dt.maHoaDon AND ct.maSanPham=dt.maSanPhamCu
        JOIN dbo.SanPham spMoi ON spMoi.maSanPham=dt.maSanPhamMoi
        WHERE dt.loaiXuLy='DOI' AND
              (h.trangThai<>'DA_THANH_TOAN' OR dt.ngayDoi<h.ngayLap
               OR dt.ngayDoi>DATEADD(HOUR,24,h.ngayLap)
               OR spMoi.giaBan<ct.donGia
               OR dt.chenhLech<>(spMoi.giaBan-ct.donGia)
               OR dt.tienHoan<>0 OR dt.soLuongXuLy>ct.soLuong)
    )
        THROW 51038, N'Test seed: phieu doi hang sai dieu kien; da rollback.', 1;

    -- Phieu ket ca can khop doanh thu da thanh toan cua ca da dong.
    IF EXISTS (
        SELECT 1 FROM dbo.PhieuKetCa p
        OUTER APPLY (
            SELECT COALESCE(SUM(CASE WHEN h.phuongThucThanhToan='TIEN_MAT' THEN h.tienPhaiThu ELSE 0 END),0) cash,
                   COALESCE(SUM(CASE WHEN h.phuongThucThanhToan='CHUYEN_KHOAN' THEN h.tienPhaiThu ELSE 0 END),0) bank
            FROM dbo.HoaDon h WHERE h.maCa=p.maCa AND h.trangThai='DA_THANH_TOAN'
        ) agg
        WHERE p.tienMat<>p.soTienBanDauCa+agg.cash OR p.tienCK<>agg.bank
           OR p.tongTienKetCa<>p.tienMat+p.tienCK
    )
        THROW 51039, N'Test seed: phieu ket ca khong khop doanh thu da thanh toan; da rollback.', 1;

    -- Cam giao dich doi/tra khong co san pham goc tren hoa don.
    IF EXISTS (
        SELECT 1 FROM dbo.DoiTra dt
        WHERE NOT EXISTS (SELECT 1 FROM dbo.ChiTietHoaDon_SanPham ct
                          WHERE ct.maHoaDon=dt.maHoaDon AND ct.maSanPham=dt.maSanPhamCu)
    )
        THROW 51040, N'Test seed: phieu doi tra khong co san pham goc; da rollback.', 1;

    -- Dam bao du lieu thuc hanh cho man Hoa Don: 5 don da thanh toan tai ca dang mo.
    IF (SELECT COUNT(*) FROM dbo.HoaDon WHERE maCa='CA0015' AND trangThai='DA_THANH_TOAN')<>5
        THROW 51041, N'Test seed: ca dang mo phai co dung 5 hoa don thanh toan de demo.', 1;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO

-- KIEM TRA: khong lay hash mat khau; so lieu de doi chieu TrangChu/ThongKe.
SELECT DB_NAME() AS tenDatabase,
       (SELECT COUNT(*) FROM dbo.NhanVien) AS soNhanVien,
       (SELECT COUNT(*) FROM dbo.KhachHang) AS soKhachHang,
       (SELECT COUNT(*) FROM dbo.ThuCung) AS soThuCung,
       (SELECT COUNT(*) FROM dbo.SanPham) AS soSanPham,
       (SELECT COUNT(*) FROM dbo.DichVuSpa) AS soDichVuSpa,
       (SELECT COUNT(*) FROM dbo.LichHen) AS soLichHen,
       (SELECT COUNT(*) FROM dbo.HoaDon) AS soHoaDon,
       (SELECT COUNT(*) FROM dbo.DoiTra) AS soDoiTra,
       (SELECT COUNT(*) FROM dbo.PhieuKetCa) AS soPhieuKetCa;
SELECT (SELECT COUNT(*) FROM dbo.LichHen WHERE thoiGianHen >= CONVERT(DATE,'2026-12-09')
      AND thoiGianHen < DATEADD(DAY,1,CONVERT(DATE,'2026-12-09')) AND trangThai<>'HUY') AS lichHenNgay0912,
       (SELECT COUNT(*) FROM dbo.HoaDon WHERE ngayLap >= CONVERT(DATE,'2026-12-09')
      AND ngayLap < DATEADD(DAY,1,CONVERT(DATE,'2026-12-09')) AND trangThai='DA_THANH_TOAN') AS hoaDonNgay0912,
       (SELECT COALESCE(SUM(tienPhaiThu),0) FROM dbo.HoaDon WHERE ngayLap >= CONVERT(DATE,'2026-12-09')
      AND ngayLap < DATEADD(DAY,1,CONVERT(DATE,'2026-12-09')) AND trangThai='DA_THANH_TOAN') AS doanhThuNgay0912;
GO

-- KIEM TRA UI HOA DON: toi da 5 hoa don moi nhat o ca dang mo, khong tai toan bo lich su.
SELECT TOP (5) h.maHoaDon, h.ngayLap, h.maCa, h.maNV, h.trangThai,
       h.phuongThucThanhToan, h.tienPhaiThu
FROM dbo.HoaDon h
WHERE h.maCa = 'CA0015'
ORDER BY h.ngayLap DESC, h.maHoaDon DESC;
GO