package com.mall.service;

import java.io.*;

// 文件管理工具：专门负责“存档”和“读档”
public class FileManager {

    /**
     * 保存数据到文件
     * @param data 要保存的对象 (List 或 Map)
     * @param fileName 文件名
     */
    public static void save(Object data, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(data);
            // System.out.println("数据已保存至: " + fileName); // 调试用，嫌吵可以注释掉
        } catch (IOException e) {
            System.err.println("保存文件失败 [" + fileName + "]: " + e.getMessage());
        }
    }

    /**
     * 从文件读取数据
     * @param fileName 文件名
     * @return 读取到的对象，如果文件不存在则返回 null
     */
    public static Object load(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            return null; // 文件不存在，说明是第一次运行
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("读取文件失败 [" + fileName + "]: " + e.getMessage());
            return null;
        }
    }
}