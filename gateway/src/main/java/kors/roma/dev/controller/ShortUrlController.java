package kors.roma.dev.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import kors.roma.dev.dto.request.ShortUrlCreationReq;
import kors.roma.dev.dto.response.ShortUrlResponseDTO;

@RestController
@RequestMapping("api/v1/")
public class ShortUrlController {
    
    @RequestMapping(path="urls",method=RequestMethod.POST)
    public ResponseEntity<ShortUrlResponseDTO> createShortUrl(@RequestBody ShortUrlCreationReq req){
        if(req.shortUrl() == null || req.shortUrl().isBlank()){
            return ResponseEntity.badRequest().build();
        }

        String url = req.shortUrl();
        //urlClient.shortenUrl(url);
    }
}
