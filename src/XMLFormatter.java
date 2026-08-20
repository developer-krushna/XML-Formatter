/*
 * XMLFormatter - An Advanced xml reformatter with proper indentation feature
 * Copyright 2024-26, developer-krushna
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of developer-krushna nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 *
 * Please contact Krushna by email mt.modder.hub@gmail.com if you need
 * additional information or have any questions
 */

import java.io.ByteArrayInputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Author @developer-krushna
 *  Special thanks to Stack Overflow users and ChatGPT(For code structuring)
 * A decompiled code of ApkTool M with code enhancement 
 * Added a special case Better handling the values like styles , color strings etc 
 */
public class XMLReformatter {
    private String indentationString = "    ";
    private final StringBuilder formattedXmlBuilder = new StringBuilder();

    /**
     * Set the indentation size in spaces.
     */
    public void setIndentation(int level) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < level; i++) {
            sb.append(" ");
        }
        this.indentationString = sb.toString();
    }

    /**
     * Set a custom indentation string (e.g., "\t").
     */
    public void setIndentationString(String indentationString) {
        this.indentationString = indentationString;
    }

    private boolean hasElementChild(Node node) {
        NodeList childNodes = node.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            if (childNodes.item(i).getNodeType() == Node.ELEMENT_NODE) {
                return true;
            }
        }
        return false;
    }

    private void formatNode(Node node, String indentation) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            String nodeName = node.getNodeName();
            NamedNodeMap attributes = node.getAttributes();
            NodeList childNodes = node.getChildNodes();
            
            boolean hasChildren = hasElementChild(node);

            if (childNodes.getLength() == 0) {
                // If no child nodes, format as self-closing tag
                this.formattedXmlBuilder.append("\n")
                        .append(indentation)
                        .append("<")
                        .append(nodeName)
                        .append(attributes == null ? "" : formatAttributes(attributes, indentation, false))
                        .append(" />");
            } else if (!hasChildren) {
                // Simple tag with only text content (like <color> or <item>)
                // For simple tags, we force attributes to stay on a single line
                String textContent = node.getTextContent().trim();
                this.formattedXmlBuilder.append("\n")
                        .append(indentation)
                        .append("<")
                        .append(nodeName)
                        .append(attributes == null ? "" : formatAttributes(attributes, indentation, true))
                        .append(">")
                        .append(textContent)
                        .append("</")
                        .append(nodeName)
                        .append(">");
            } else {
                // Format as structured tag with child elements
                // Special case: Keep <style> attributes on a single line for better readability in styles.xml
                boolean forceSingleLineAttr = "style".equals(nodeName);
                
                this.formattedXmlBuilder.append("\n")
                        .append(indentation)
                        .append("<")
                        .append(nodeName)
                        .append(attributes == null ? "" : formatAttributes(attributes, indentation, forceSingleLineAttr))
                        .append(">");

                // Format child nodes
                for (int i = 0; i < childNodes.getLength(); i++) {
                    formatNode(childNodes.item(i), indentation + this.indentationString);
                }

                // Close tag
                this.formattedXmlBuilder.append("\n")
                        .append(indentation)
                        .append("</")
                        .append(nodeName)
                        .append(">");
            }
        } else if (node.getNodeType() == Node.COMMENT_NODE) {
            // Format comment node
            this.formattedXmlBuilder.append("\n")
                    .append(indentation)
                    .append("<!--")
                    .append(node.getTextContent())
                    .append("-->");
        } else if (node.getNodeType() == Node.TEXT_NODE) {
            // Handle plain text nodes outside of simple element tags
            String content = node.getTextContent().trim();
            if (!content.isEmpty()) {
                this.formattedXmlBuilder.append(content);
            }
        }
    }

    private String formatAttributes(NamedNodeMap namedNodeMap, String indentation, boolean forceSingleLine) {
        StringBuilder attributeStringBuilder = new StringBuilder();
        int length = namedNodeMap.getLength();
        if (length == 0) return "";
        
        // Wrap if 2 or more attributes, unless forced single line (simple tags)
        boolean useNewline = !forceSingleLine && length > 1;

        for (int i = 0; i < length; i++) {
            if (useNewline) {
                attributeStringBuilder.append("\n").append(indentation).append(this.indentationString);
            } else {
                attributeStringBuilder.append(" ");
            }
            Node attributeNode = namedNodeMap.item(i);
            attributeStringBuilder.append(attributeNode.getNodeName())
                    .append("=\"")
                    .append(attributeNode.getNodeValue())
                    .append("\"");
        }
        return attributeStringBuilder.toString();
    }

    /**
     * Format the given XML content using the default style.
     */
    public String format(String xmlContent) {
        if (!isValidXml(xmlContent)) {
            return null;
        }
        
        this.formattedXmlBuilder.setLength(0);
        try {
            String trimmedXml = xmlContent.trim();
            if (trimmedXml.startsWith("<?")) {
                int endIdx = trimmedXml.indexOf("?>");
                if (endIdx != -1) {
                    this.formattedXmlBuilder.append(trimmedXml.substring(0, endIdx + 2));
                }
            }
            
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(xmlContent.getBytes());
            Document parse = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(byteArrayInputStream);
            if (parse == null) {
                return null;
            }
            
            parse.normalize();
            NodeList childNodes = parse.getChildNodes();
            if (childNodes != null) {
                for (int i = 0; i < childNodes.getLength(); i++) {
                    formatNode(childNodes.item(i), "");
                }
            }
            
            String result = this.formattedXmlBuilder.toString().trim();
            this.formattedXmlBuilder.setLength(0);
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Check if the XML text is valid.
     */
    public boolean isValidXml(String xmlContent) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(xmlContent.getBytes());
            Document parse = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(byteArrayInputStream);
            if (parse == null) {
                return false;
            }
            parse.normalize();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
