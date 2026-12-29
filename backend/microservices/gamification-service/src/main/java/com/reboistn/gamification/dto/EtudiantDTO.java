/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package com.reboistn.gamification.dto;

import lombok.Generated;

public class EtudiantDTO {
    private String id;
    private String email;
    private String nom;
    private String prenom;
    private String identifiant;
    private Double gpa;
    private String photo;
    private String bio;

    @Generated
    public EtudiantDTO() {
    }

    @Generated
    public String getId() {
        return this.id;
    }

    @Generated
    public String getEmail() {
        return this.email;
    }

    @Generated
    public String getNom() {
        return this.nom;
    }

    @Generated
    public String getPrenom() {
        return this.prenom;
    }

    @Generated
    public String getIdentifiant() {
        return this.identifiant;
    }

    @Generated
    public Double getGpa() {
        return this.gpa;
    }

    @Generated
    public String getPhoto() {
        return this.photo;
    }

    @Generated
    public String getBio() {
        return this.bio;
    }

    @Generated
    public void setId(String id) {
        this.id = id;
    }

    @Generated
    public void setEmail(String email) {
        this.email = email;
    }

    @Generated
    public void setNom(String nom) {
        this.nom = nom;
    }

    @Generated
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    @Generated
    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    @Generated
    public void setGpa(Double gpa) {
        this.gpa = gpa;
    }

    @Generated
    public void setPhoto(String photo) {
        this.photo = photo;
    }

    @Generated
    public void setBio(String bio) {
        this.bio = bio;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EtudiantDTO)) {
            return false;
        }
        EtudiantDTO other = (EtudiantDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Double this$gpa = this.getGpa();
        Double other$gpa = other.getGpa();
        if (this$gpa == null ? other$gpa != null : !((Object)this$gpa).equals(other$gpa)) {
            return false;
        }
        String this$id = this.getId();
        String other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) {
            return false;
        }
        String this$email = this.getEmail();
        String other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) {
            return false;
        }
        String this$nom = this.getNom();
        String other$nom = other.getNom();
        if (this$nom == null ? other$nom != null : !this$nom.equals(other$nom)) {
            return false;
        }
        String this$prenom = this.getPrenom();
        String other$prenom = other.getPrenom();
        if (this$prenom == null ? other$prenom != null : !this$prenom.equals(other$prenom)) {
            return false;
        }
        String this$identifiant = this.getIdentifiant();
        String other$identifiant = other.getIdentifiant();
        if (this$identifiant == null ? other$identifiant != null : !this$identifiant.equals(other$identifiant)) {
            return false;
        }
        String this$photo = this.getPhoto();
        String other$photo = other.getPhoto();
        if (this$photo == null ? other$photo != null : !this$photo.equals(other$photo)) {
            return false;
        }
        String this$bio = this.getBio();
        String other$bio = other.getBio();
        return !(this$bio == null ? other$bio != null : !this$bio.equals(other$bio));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof EtudiantDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Double $gpa = this.getGpa();
        result = result * 59 + ($gpa == null ? 43 : ((Object)$gpa).hashCode());
        String $id = this.getId();
        result = result * 59 + ($id == null ? 43 : $id.hashCode());
        String $email = this.getEmail();
        result = result * 59 + ($email == null ? 43 : $email.hashCode());
        String $nom = this.getNom();
        result = result * 59 + ($nom == null ? 43 : $nom.hashCode());
        String $prenom = this.getPrenom();
        result = result * 59 + ($prenom == null ? 43 : $prenom.hashCode());
        String $identifiant = this.getIdentifiant();
        result = result * 59 + ($identifiant == null ? 43 : $identifiant.hashCode());
        String $photo = this.getPhoto();
        result = result * 59 + ($photo == null ? 43 : $photo.hashCode());
        String $bio = this.getBio();
        result = result * 59 + ($bio == null ? 43 : $bio.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "EtudiantDTO(id=" + this.getId() + ", email=" + this.getEmail() + ", nom=" + this.getNom() + ", prenom=" + this.getPrenom() + ", identifiant=" + this.getIdentifiant() + ", gpa=" + this.getGpa() + ", photo=" + this.getPhoto() + ", bio=" + this.getBio() + ")";
    }
}

