package com.iset.gestion_projet.DTOS;

import lombok.Data;

@Data
public class MantisResponse {
    private String mantisIssueId;
    private String mantisUrl;
    private boolean success;
    private String message;
}