package com.example.latihan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

class Database {
    
    public static Connection connection() {
        try {
            return DriverManager.getConnection("jdbc:postgresql://localhost:5432/tagihan_air", "postgres", "m0W1n9128");
        } catch (SQLException e) {
            throw new RuntimeException("Yah gagal! Silahkan coba lagi.", e);
        }
    }

    public static void simpanTagihan(Pembayaran tg) {
        try (Connection conn = connection()) {
            
            String sqlPelanggan = "insert into pelanggan(nomor_pelanggan, nama_pelanggan) " +
                                "values(?, ?) on conflict (nomor_pelanggan) do nothing";
            
            PreparedStatement ps1 = conn.prepareStatement(sqlPelanggan);
            ps1.setString(1, tg.nomorPelanggan);
            ps1.setString(2, tg.namaPelanggan);
            ps1.executeUpdate();
 
            String sqlTagihan = "insert into tagihan(pelanggan_id, pemakaian, keterlambatan, " +
                                "total_tagihan, denda, biaya_admin, total_bayar, " +
                                "metode_pembayaran, status_pembayaran) " +
                                "values((select id from pelanggan where nomor_pelanggan = ?), " +
                                "?, ?, ?, ?, ?, ?, ?, ?)";
            
            PreparedStatement ps2 = conn.prepareStatement(sqlTagihan);
            ps2.setString(1, tg.nomorPelanggan);
            ps2.setInt(2, tg.pemakaian);
            ps2.setInt(3, tg.keterlambatan);
            ps2.setInt(4, (int) tg.totalTagihan);
            ps2.setInt(5, (int) tg.denda);
            ps2.setInt(6, (int) tg.biayaAdmin);
            ps2.setInt(7, (int) tg.totalBayar);
            ps2.setString(8, tg.getMetodePembayaran()); 
            ps2.setString(9, tg.getStatusPembayaran());
            ps2.executeUpdate();
            System.out.println("Data berhasil disimpan!");

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}