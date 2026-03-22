package cn.gitee.zhousproudphoenix.techblog.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class HtmlUtils {

    @Value("${spring.file-storage.aliyun-oss[0].domain}")
    private String baseUrl;

    /**
     * 获取HTML富文本的前n个可见字符
     * @param html 原始的HTML字符串
     * @param extractLength 需要截取的字符数量
     * @return 截取后的纯文本
     */
    public String getHtmlTextPrefix(String html, int extractLength) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        if (extractLength <= 0) {
            return "";
        }

        // 使用 Jsoup 解析 HTML 并提取纯文本
        Document doc = Jsoup.parse(html);
        String text = doc.text();

        // 截取前 length 个字符
        if (text.length() <= extractLength) {
            return text;
        } else {
            return text.substring(0, extractLength);
        }
    }

    /**
     * 从 HTML 内容中提取第一个 <img> 标签的 src URL，并支持基础 URL 解析
     * （将相对路径转换为绝对路径）
     * @param html HTML 字符串内容
     * @return 第一个图片的绝对 URL，如果未找到则返回 null
     */
    public String getFirstAbsoluteImageUrl(String html) {
        if (html == null || html.isEmpty()) {
            return null;
        }

        try {
            Document doc = Jsoup.parse(html, baseUrl); // 关键：传入 baseUrl
            Element img = doc.selectFirst("img[src]");

            if (img != null) {
                // abs:src 会自动将相对路径转换为基于 baseUrl 的绝对路径
                // 自动拼接baseUrl在src前面，如果src前缀已经是baseUrl则不处理
                String absoluteUrl = img.absUrl("src");
                return absoluteUrl.isEmpty() ? img.attr("src") : absoluteUrl;
            }
        } catch (Exception e) {
            log.error("图片加载失败");
        }

        return null;
    }
}
