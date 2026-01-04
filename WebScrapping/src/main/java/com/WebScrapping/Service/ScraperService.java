package com.WebScrapping.Service;

import com.WebScrapping.model.ScrapeResponse;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScraperService {

    public ScrapeResponse webScrape(String url) throws IOException {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(5000)
                .get();

        List<String> images = new ArrayList<>();
        List<String> videos = new ArrayList<>();
        List<String> links = new ArrayList<>();

        for (Element img:doc.select("img")) {
            String src = img.absUrl("src") ;
            if(!src.isEmpty()){
                images.add((src));
            }
        }
        for (Element video:doc.select("video")) {
            String src = video.absUrl("src") ;
            if(!src.isEmpty()){
                videos.add((src));
            }
        }
        for (Element link:doc.select("a[href]")) {
            String href = link.absUrl("href") ;
            if(!href.isEmpty()){
                links.add((href));
            }
        }

        ScrapeResponse response = new ScrapeResponse();
        response.setImages(images);
        response.setVideo(videos);
        response.setLinks(links);
        return response ;
    }

}
