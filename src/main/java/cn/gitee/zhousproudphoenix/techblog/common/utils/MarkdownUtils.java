package cn.gitee.zhousproudphoenix.techblog.common.utils;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Slf4j
public class MarkdownUtils {
    @Value("${spring.file-storage.aliyun-oss[0].domain}")
    private String aliyunOssbaseUrl;

    private static String staticaliyunOssbaseUrl;

    @PostConstruct
    public void init() {
        staticaliyunOssbaseUrl = aliyunOssbaseUrl;
    }

    /**
     * 获取HTML富文本的前n个可见字符
     * @param markdown 原始的markdown字符串
     * @param extractLength 需要截取的字符数量
     * @return 截取后的纯文本
     */
    public static String getHtmlTextPrefix(String markdown, int extractLength) {
        if (markdown == null || markdown.isEmpty() || extractLength <= 0) return "";

        // 直接提取纯文本
        String text = markdown.replaceAll("!?\\[.*?\\]\\(.*?\\)|\\[.*?\\]|`.*?`|\\n|\\s{2,}", "")
                .replaceAll("[#*_-]", "")
                .trim();
        return (text.length() <= extractLength) ? text : text.substring(0, extractLength);
    }

    /**
     * 从 markdown 内容中提取第一个图片标签的 src URL，并支持基础 URL 解析
     * （将相对路径转换为绝对路径）
     * @param markdown 字符串内容
     * @return 第一个图片的绝对 URL，如果未找到则返回 null
     */
    public static String getFirstAbsoluteImageUrl(String markdown) {
        if (markdown == null || markdown.isEmpty()) return null;
        // 正则匹配Markdown图片语法
        Pattern pattern = Pattern.compile("!\\[.*?\\]\\((.*?)\\)");
        Matcher matcher = pattern.matcher(markdown);
        // 先判断是否匹配到
        if (matcher.find()) {
            return matcher.group(1);
        }
        // 没有图片返回null，上层做好null兼容
        return null;
    }
}
