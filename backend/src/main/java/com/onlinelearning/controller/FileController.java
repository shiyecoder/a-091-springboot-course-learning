package com.onlinelearning.controller;

import com.onlinelearning.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传控制器
 * 支持图片、视频、文档等文件上传，文件保存到D盘指定目录
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 通用文件上传接口
     * @param file 上传的文件
     * @param type 文件类型：image/video/document
     * @return 文件访问URL
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file,
                                  @RequestParam(value = "type", defaultValue = "image") String type,
                                  @RequestParam(value = "oldUrl", required = false) String oldUrl) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        // 限制文件大小：图片5MB，视频1500MB，文档50MB
        long maxSize;
        switch (type) {
            case "video": maxSize = 1500 * 1024 * 1024L; break;
            case "document": maxSize = 50 * 1024 * 1024L; break;
            default: maxSize = 5 * 1024 * 1024L; break;
        }
        if (file.getSize() > maxSize) {
            return Result.error("文件大小超过限制");
        }

        try {
            // 删除旧文件（重新上传时覆盖）
            if (oldUrl != null && !oldUrl.isEmpty()) {
                deleteOldFile(oldUrl);
            }
            // 按日期分目录存储
            String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String dir = uploadPath + type + "/" + datePath + "/";
            File dirFile = new File(dir);
            if (!dirFile.exists()) {
                dirFile.mkdirs();
            }
            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString().replaceAll("-", "") + ext;
            // 保存文件
            File savedFile = new File(dir + fileName);
            file.transferTo(savedFile);
            // 视频文件自动处理faststart（将moov atom移到文件头部，确保大视频可正常播放）
            if ("video".equals(type) && fileName.toLowerCase().endsWith(".mp4")) {
                fixMoovAtom(savedFile.getAbsolutePath());
            }
            // 确保文件存在后再返回URL，避免数据库和磁盘不一致
            if (!savedFile.exists() || savedFile.length() == 0) {
                return Result.error("文件上传失败：文件处理后丢失，请重新上传");
            }
            // 返回可访问的URL路径
            String url = "/api/file/preview/" + type + "/" + datePath + "/" + fileName;
            return Result.success(url);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 头像上传(单独接口，方便前端调用)
     */
    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return upload(file, "avatar", null);
    }

    /**
     * 文件预览/下载 - 支持视频Range请求（拖动进度条、大文件播放）
     */
    @GetMapping("/preview/**")
    public void preview(HttpServletRequest request, HttpServletResponse response) {
        try {
            // 从URI中提取文件相对路径
            String uri = request.getRequestURI();
            String relativePath = uri.substring("/api/file/preview/".length());
            relativePath = URLDecoder.decode(relativePath, "UTF-8");

            // 安全校验：防止目录穿越
            if (relativePath.contains("..")) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            File file = new File(uploadPath + relativePath);
            if (!file.exists() || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            long fileLength = file.length();
            String contentType = guessContentType(file.getName());
            response.setContentType(contentType);
            response.setHeader("Accept-Ranges", "bytes");

            // 处理Range请求（视频拖动/大文件分段加载必需）
            String rangeHeader = request.getHeader("Range");
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                String[] ranges = rangeHeader.substring(6).split("-");
                long start = Long.parseLong(ranges[0]);
                long end = (ranges.length > 1 && !ranges[1].isEmpty()) ? Long.parseLong(ranges[1]) : fileLength - 1;
                if (start > end || start >= fileLength) {
                    response.setStatus(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
                    response.setHeader("Content-Range", "bytes */" + fileLength);
                    return;
                }
                long contentLength = end - start + 1;
                response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
                response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);
                response.setContentLengthLong(contentLength);

                try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                    raf.seek(start);
                    byte[] buffer = new byte[65536];
                    long remaining = contentLength;
                    OutputStream out = response.getOutputStream();
                    while (remaining > 0) {
                        int read = raf.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                        if (read <= 0) break;
                        out.write(buffer, 0, read);
                        remaining -= read;
                    }
                    out.flush();
                }
            } else {
                // 无Range头的普通请求：返回200 + Content-Length，浏览器根据Accept-Ranges自行发起Range请求
                response.setContentLengthLong(fileLength);
                try (FileInputStream fis = new FileInputStream(file);
                     OutputStream out = response.getOutputStream()) {
                    byte[] buffer = new byte[65536];
                    int read;
                    while ((read = fis.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                }
            }
        } catch (IOException e) {
            // 客户端断开连接（如视频拖动进度条），忽略 Broken pipe 异常
            String msg = e.getMessage();
            if (msg == null || (!msg.contains("Broken pipe") && !msg.contains("Connection reset")
                    && !msg.contains("你的主机中的软件中止了一个已建立的连接"))) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 删除旧文件（重新上传时调用）
     */
    private void deleteOldFile(String oldUrl) {
        try {
            // URL格式: /api/file/preview/video/2026/04/09/xxx.mp4
            String prefix = "/api/file/preview/";
            if (oldUrl.startsWith(prefix)) {
                String relativePath = oldUrl.substring(prefix.length());
                if (relativePath.contains("..")) return; // 安全校验
                File oldFile = new File(uploadPath + relativePath);
                if (oldFile.exists() && oldFile.isFile()) {
                    oldFile.delete();
                }
            }
        } catch (Exception e) {
            // 删除失败不影响上传
        }
    }

    /**
     * 修复MP4文件的moov atom位置（移到文件头部），确保大视频可流式播放
     * 调用Python qtfaststart库处理，如果环境不可用则跳过
     */
    private void fixMoovAtom(String filePath) {
        try {
            String fixedPath = filePath + ".faststart.mp4";
            ProcessBuilder pb = new ProcessBuilder("python", "-m", "qtfaststart", filePath, fixedPath);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            // 读取输出防止阻塞
            try (InputStream is = process.getInputStream()) {
                byte[] buf = new byte[1024];
                while (is.read(buf) != -1) {}
            }
            int exitCode = process.waitFor();
            File original = new File(filePath);
            File fixed = new File(fixedPath);
            if (exitCode == 0 && fixed.exists() && fixed.length() > 0) {
                // 用 Files.move 原子替换，避免 Windows 上 renameTo 失败导致文件丢失
                Files.move(fixed.toPath(), original.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } else {
                // 处理失败，删除临时文件，保留原文件
                if (fixed.exists()) fixed.delete();
            }
        } catch (Exception e) {
            // qtfaststart不可用，跳过处理
        }
    }

    /** 根据文件扩展名猜测Content-Type */
    private String guessContentType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".mp4")) return "video/mp4";
        if (lower.endsWith(".webm")) return "video/webm";
        if (lower.endsWith(".ogg")) return "video/ogg";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".doc") || lower.endsWith(".docx")) return "application/msword";
        if (lower.endsWith(".xls") || lower.endsWith(".xlsx")) return "application/vnd.ms-excel";
        if (lower.endsWith(".ppt") || lower.endsWith(".pptx")) return "application/vnd.ms-powerpoint";
        return "application/octet-stream";
    }
}
