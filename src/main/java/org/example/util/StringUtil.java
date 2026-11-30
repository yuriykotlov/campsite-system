package org.example.util;

import org.example.data_structures.LinkedList;
import org.example.model.PlotType;

public class StringUtil {
    // Check if the `source` string is not NULL or EMPTY. If so, return the `resolution` string.
    public static String resolveIfNullOrEmpty(String source, String resolution){
        if(source == null || source.isEmpty()){
            return resolution;
        }
        return source;
    }

    public static boolean notNullOrEmpty(String source){
        return source != null && !source.isEmpty();
    }

    // Concatenate a LinkedList of type String into one String variable
    public static String linkedListToString(LinkedList<String> linkedList){
        String finalString = "";
        for(String string : linkedList){
            finalString += string;
        }
        return finalString;
    }

    public static String plotTypeToString(PlotType plotType){
        switch(plotType){
            case STATIC_MOBILE_HOME: return "Static Mobile Home";
            case BUNGALOW: return "Bungalow";
            case TENT: return "Tent";
        }

        return "Empty";
    }
}
