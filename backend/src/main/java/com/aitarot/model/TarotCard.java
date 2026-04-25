package com.aitarot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TarotCard {
    private String id;
    private String name;
    private String nameCn;
    private String type;
    private boolean upright;
    private String imagePath;
    private String uprightMeaning;
    private String reversedMeaning;
}
