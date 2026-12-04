package com.titipet.tests;

import com.titipet.bus.MatKhauEmailService;
import com.titipet.bus.MatKhauService;

import java.util.Map;

/** Smoke test không cần CSDL/mạng: quy tắc mật khẩu và kiểm tra cấu hình SMTP. */
public class MatKhauRuleSmokeTest {
    public static void main(String[] args) {
        thatBai("Ab1!", "ít nhất 8");
        thatBai("abcdefg1!", "chữ hoa");
        thatBai("Abcdefgh!", "chữ số");
        thatBai("Abcdefg12", "ký tự đặc biệt");
        MatKhauService.kiemTraQuyTac("Abcdefg1!");

        try {
            new MatKhauEmailService(Map.<String, String>of()::get).kiemTraCauHinh();
            throw new AssertionError("Phải báo thiếu cấu hình");
        } catch (IllegalStateException ex) {
            if (!ex.getMessage().contains("TITIPET_SMTP_USER")) throw new AssertionError(ex.getMessage());
        }
        new MatKhauEmailService(Map.of("TITIPET_SMTP_USER", "a@b.c", "TITIPET_SMTP_PASSWORD", "x")::get)
                .kiemTraCauHinh();
        System.out.println("OK");
    }

    private static void thatBai(String mk, String phan) {
        try {
            MatKhauService.kiemTraQuyTac(mk);
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage().contains(phan)) return;
            throw new AssertionError(ex.getMessage());
        }
        throw new AssertionError("Phải từ chối: " + mk);
    }
}
