package com.smurfchad.file_conversion_service.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.repository.InboxEventRepository;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@RequiredArgsConstructor
@Slf4j 
public class FileConversionService {

    private InboxEventRepository inboxEventRepository;

    public  void convert(UUID id, String path){
        if (inboxEventRepository.existsById(id)){
            log.info("event is already done");
            return;
        }

    }
}
