package com.example.currencyrates;

import android.util.Log;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class Parser {

    private static final String TAG = "Parser";

    public ArrayList<String> parseData(String xmlData) throws Exception {
        Log.d(TAG, "parseData() called");

        ArrayList<String> currencyRates = new ArrayList<>();

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);

        DocumentBuilder builder = factory.newDocumentBuilder();

        Document document = builder.parse(
                new InputSource(new StringReader(xmlData)));

        NodeList nodes = document.getElementsByTagNameNS("*", "Cube");

        for (int i = 0; i < nodes.getLength(); i++) {

            Element element = (Element) nodes.item(i);

            if (element.hasAttribute("currency")
                    && element.hasAttribute("rate")) {

                String currencyCode = element.getAttribute("currency");
                String currencyRate = element.getAttribute("rate");

                currencyRates.add(currencyCode + " – " + currencyRate);
            }
        }

        Log.d(TAG, "Parsed currencies: " + currencyRates.size());

        return currencyRates;
    }
}