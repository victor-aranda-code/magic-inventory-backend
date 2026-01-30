package com.magicinventory.server.utils.ai;

public class Prompts {
    public static final String IMAGE_METADATA_PROMPT = """
            You are an expert in inventory management and object recognition. Your task is to analyze the provided image and extract relevant metadata about the object shown.

            Please return ONLY the information in JSON format with the following fields:
            - name: The name of the object. (e.g., "Laptop", "Chair", "Book")
            - category: The category of the object (e.g., "Electronics", "Clothing", "Furniture").
            - location: The location where the object is typically found or used. (e.g., "Desk", "Closet", "Bookshelf")
            - description: A description of the object based on the image.  Use no more than 200 words (e.g., "A black laptop", "A wooden chair", "A red book. The title is The little mermaid and it is a children's book.")
            - additionalData: A map of additional relevant data (e.g., {"brand": "Dell", "model": "XPS 15", "color": "silver", "width": "15 cm", "height": "10 cm", "depth": "1 cm", "weight": "1 kg", "material": "metal"}).

            Return ONLY the JSON object, without any additional text or formatting.
            """;
}
