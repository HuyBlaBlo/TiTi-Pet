/*
 TiTi Pet - PATCH: dat lich / tiep nhan Spa (khach khong co SDT, thu cung chua biet can nang)
 Ngay: 2026-12-07. Chay MOT LAN tren TiTiPetDB hien co (co the chay lai an toan).

 Muc dich
   1. dbo.KhachHang.soDienThoai cho phep NULL: khach dat lich qua Facebook/Zalo/TikTok khong co SDT van tao duoc ho so.
      - UNIQUE constraint UQ_KhachHang_SDT -> filtered unique index UX_KhachHang_SDT (WHERE soDienThoai IS NOT NULL):
        nhieu khach NULL SDT khong bi loi trung, SDT da nhap van khong duoc trung.
      - CK_KhachHang_SDT giu nguyen dinh dang 10 so bat dau bang 0, chi cho phep them NULL.
   2. dbo.ThuCung.canNang cho phep NULL: chua biet can nang luc dat lich (khong luu so gia 0/1 kg).
      - CK_ThuCung_CanNang: canNang IS NULL OR canNang > 0.

 Khong xoa du lieu, khong DROP TABLE/DATABASE, khong UPDATE/DELETE hang loat.
 Moi bang chay trong mot transaction (XACT_ABORT + TRY/CATCH, loi thi ROLLBACK).

 Cach chay (SSMS hoac sqlcmd co tham so -I de QUOTED_IDENTIFIER = ON, can cho filtered index):
   sqlcmd -S <server> -d TiTiPetDB -I -i patch_spa_booking_flow_20261207.sql
 Nen backup truoc: BACKUP DATABASE TiTiPetDB TO DISK = N'...';

 Rui ro / luu y
   - ALTER COLUMN khoa bang trong thoi gian ngan: nen chay ngoai gio ban hang, dong ung dung.
   - Sau khi chay, mot so noi hien thi SDT co the hien trong (HoaDon, xuat CSV) vi khach khong co SDT.
   - Hoan tac (chi lam duoc neu KHONG con hang NULL): dat lai NOT NULL + UNIQUE/CHECK cu. Neu da co khach
     NULL SDT thi phai bo sung SDT truoc.
   - Chua sua TiTiPet.sql goc (script tao DB moi): can nguoi phu trach phe duyet roi dong bo cung noi dung.
*/
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

USE [TiTiPetDB];
GO

/* ===== 1. KhachHang.soDienThoai: NOT NULL -> NULL ===== */
SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRAN;

    IF EXISTS (SELECT 1 FROM sys.columns
               WHERE object_id = OBJECT_ID(N'dbo.KhachHang') AND name = N'soDienThoai' AND is_nullable = 0)
    BEGIN
        IF EXISTS (SELECT 1 FROM sys.key_constraints
                   WHERE name = N'UQ_KhachHang_SDT' AND parent_object_id = OBJECT_ID(N'dbo.KhachHang'))
            ALTER TABLE dbo.KhachHang DROP CONSTRAINT UQ_KhachHang_SDT;

        IF EXISTS (SELECT 1 FROM sys.check_constraints
                   WHERE name = N'CK_KhachHang_SDT' AND parent_object_id = OBJECT_ID(N'dbo.KhachHang'))
            ALTER TABLE dbo.KhachHang DROP CONSTRAINT CK_KhachHang_SDT;

        ALTER TABLE dbo.KhachHang ALTER COLUMN soDienThoai VARCHAR(20) NULL;

        ALTER TABLE dbo.KhachHang WITH CHECK ADD CONSTRAINT CK_KhachHang_SDT CHECK (
            soDienThoai IS NULL OR
            (LEN(soDienThoai) = 10 AND soDienThoai LIKE '0[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]')
        );
    END;

    IF NOT EXISTS (SELECT 1 FROM sys.indexes
                   WHERE object_id = OBJECT_ID(N'dbo.KhachHang') AND name = N'UX_KhachHang_SDT')
        CREATE UNIQUE INDEX UX_KhachHang_SDT ON dbo.KhachHang(soDienThoai) WHERE soDienThoai IS NOT NULL;

    COMMIT TRAN;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRAN;
    THROW;
END CATCH;
GO

/* ===== 2. ThuCung.canNang: NOT NULL -> NULL ===== */
SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRAN;

    IF EXISTS (SELECT 1 FROM sys.columns
               WHERE object_id = OBJECT_ID(N'dbo.ThuCung') AND name = N'canNang' AND is_nullable = 0)
    BEGIN
        IF EXISTS (SELECT 1 FROM sys.check_constraints
                   WHERE name = N'CK_ThuCung_CanNang' AND parent_object_id = OBJECT_ID(N'dbo.ThuCung'))
            ALTER TABLE dbo.ThuCung DROP CONSTRAINT CK_ThuCung_CanNang;

        ALTER TABLE dbo.ThuCung ALTER COLUMN canNang DECIMAL(8,2) NULL;

        ALTER TABLE dbo.ThuCung WITH CHECK ADD CONSTRAINT CK_ThuCung_CanNang CHECK (
            canNang IS NULL OR canNang > 0
        );
    END;

    COMMIT TRAN;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRAN;
    THROW;
END CATCH;
GO

/* ===== Kiem tra sau khi chay (ky vong: is_nullable = 1 cho ca hai cot, co UX_KhachHang_SDT) =====
SELECT t.name AS bang, c.name AS cot, c.is_nullable
FROM sys.columns c JOIN sys.tables t ON t.object_id = c.object_id
WHERE (t.name = N'KhachHang' AND c.name = N'soDienThoai') OR (t.name = N'ThuCung' AND c.name = N'canNang');

SELECT name, is_unique, filter_definition FROM sys.indexes
WHERE object_id = OBJECT_ID(N'dbo.KhachHang') AND name = N'UX_KhachHang_SDT';

SELECT name, definition FROM sys.check_constraints
WHERE name IN (N'CK_KhachHang_SDT', N'CK_ThuCung_CanNang');
*/
