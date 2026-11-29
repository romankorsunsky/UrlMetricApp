package kors.roma.dev.controller;

import java.util.Hashtable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;


import kors.roma.dev.clients.QrImgClient;
import kors.roma.dev.dto.request.QrImagesRequestDTO;
import kors.roma.dev.dto.response.QrImagesResponseDTO;

@Controller
@RequestMapping("api/v1")
public class QrServiceController {
    private final QrImgClient client;

    @Autowired
    public QrServiceController(QrImgClient client){
        this.client = client;
    }


    /**
     * 
     * @param req - request containing a List of URLs we want to turn into QR images
     * @return a DTO with a list containing the bytes of the qr images
     */
    @RequestMapping(path = "qr-images",method = RequestMethod.POST)
    public ResponseEntity<QrImagesResponseDTO> getQrImages(@RequestBody QrImagesRequestDTO req){
        if(req.urls() == null){
            return ResponseEntity.internalServerError().body(null);
        }
        try{
            var images = client.getImagesMap(req.urls());
            return ResponseEntity.ok(new QrImagesResponseDTO((Hashtable<String,byte[]>)images));
        }
        catch(InterruptedException e){
            return ResponseEntity.internalServerError().body(null);
        }
    }
}
