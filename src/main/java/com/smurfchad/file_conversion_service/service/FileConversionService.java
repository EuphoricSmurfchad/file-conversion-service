package com.smurfchad.file_conversion_service.service;

import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.repository.InboxEventRepository;
import com.smurfchad.file_conversion_service.dto.FileConversionDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@RequiredArgsConstructor
@Slf4j 
public class FileConversionService {

    private InboxEventRepository inboxEventRepository;

    public  void convert(FileConversionDto fileConversionDto){
        if (!inboxEventRepository.findById(fileConversionDto.id()).isEmpty()){
            log.info("event is already done");
            return;
        }

    }
}
