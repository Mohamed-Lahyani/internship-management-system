package com.iit.internship.dto;

import jakarta.validation.constraints.Size;

/** Commentaire facultatif lors d une validation. */
public record CommentaireDto(@Size(max = 1000) String texte) {
}
