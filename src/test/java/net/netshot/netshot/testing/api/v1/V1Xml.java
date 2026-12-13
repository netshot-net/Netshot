/**
 * Copyright 2013-present Netshot
 * 
 * This file is part of Netshot project.
 * 
 * Netshot is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * Netshot is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with Netshot.  If not, see <http://www.gnu.org/licenses/>.
 */
package net.netshot.netshot.testing.api.v1;

import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.junit.jupiter.api.Assertions;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The XML of the v1 API tests, written and read with the XML parser of the JDK (DOM), not with Jackson: the
 * server reads and writes XML with Jackson, so the tests check it against an independent implementation of
 * the documented XML form of the JSON bodies:
 * <ul>
 * <li>a JSON object is an element (the root element, of any name, or the element of a property), its properties
 * are child elements named after them;</li>
 * <li>a JSON array is a sequence of elements named after the property, without wrapper element;</li>
 * <li>a string, number or boolean is the text of the element;</li>
 * <li>null is an empty element with {@code xsi:nil="true"}.</li>
 * </ul>
 * The XML form can't hold an empty array (no element at all, like a missing property) nor an array in an
 * array (flattened), so {@link #write(String, JsonNode)} rejects them.
 */
public final class V1Xml {

	/** The namespace of the xsi:nil attribute. */
	private static final String XSI = XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI;

	private V1Xml() {
	}

	/**
	 * Writes a JSON object as an XML request body.
	 *
	 * @param rootName the name of the root element (not significant to the server)
	 * @param body the JSON object
	 * @return the XML text, without XML declaration
	 */
	public static String write(String rootName, JsonNode body) {
		if (!body.isObject()) {
			throw new IllegalArgumentException("The XML body must be a JSON object: " + body);
		}
		try {
			Document document = newBuilder().newDocument();
			Element root = document.createElement(rootName);
			document.appendChild(root);
			writeProperties(document, root, body);
			Transformer transformer = TransformerFactory.newDefaultInstance().newTransformer();
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			transformer.setOutputProperty(OutputKeys.INDENT, "no");
			StringWriter text = new StringWriter();
			transformer.transform(new DOMSource(document), new StreamResult(text));
			return text.toString();
		}
		catch (IllegalArgumentException e) {
			throw e;
		}
		catch (Exception e) {
			throw new IllegalStateException("Unable to write the XML of " + body, e);
		}
	}

	private static void writeProperties(Document document, Element element, JsonNode object) {
		for (Map.Entry<String, JsonNode> property : object.properties()) {
			String name = property.getKey();
			JsonNode value = property.getValue();
			if (value.isArray()) {
				if (value.isEmpty()) {
					throw new IllegalArgumentException("No XML form for the empty array " + name);
				}
				for (JsonNode item : value) {
					if (item.isArray()) {
						throw new IllegalArgumentException("No XML form for the array in an array " + name);
					}
					element.appendChild(writeValue(document, name, item));
				}
			}
			else {
				element.appendChild(writeValue(document, name, value));
			}
		}
	}

	private static Element writeValue(Document document, String name, JsonNode value) {
		Element element = document.createElement(name);
		if (value.isNull()) {
			element.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:xsi", XSI);
			element.setAttributeNS(XSI, "xsi:nil", "true");
		}
		else if (value.isObject()) {
			writeProperties(document, element, value);
		}
		else {
			element.setTextContent(value.asText());
		}
		return element;
	}

	/**
	 * Checks that an XML answer holds the same data as the JSON answer to the same request, in the documented XML
	 * form: the JSON answer gives the expected properties and their types (an array of one item being expected as
	 * one element), and no other child element is accepted.
	 *
	 * @param json the JSON answer
	 * @param xml the XML answer
	 * @param rootName the expected name of the root element
	 */
	public static void assertMatches(JsonNode json, String xml, String rootName) {
		Element root = parse(xml).getDocumentElement();
		Assertions.assertEquals(rootName, root.getTagName(), "Root element of " + xml);
		List<String> errors = new ArrayList<>();
		matchObject(json, root, "/" + rootName, errors);
		Assertions.assertEquals(List.of(), errors, "XML different from the JSON " + json + ": " + xml);
	}

	/**
	 * Parses an XML text, namespaces aware, with the XML parser of the JDK.
	 *
	 * @param xml the XML text
	 * @return the document
	 */
	public static Document parse(String xml) {
		try {
			return newBuilder().parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
		}
		catch (Exception e) {
			return Assertions.fail("Invalid XML: " + xml, e);
		}
	}

	/**
	 * Tells whether an element is nil ({@code xsi:nil="true"}).
	 *
	 * @param element the element
	 * @return true if nil
	 */
	public static boolean isNil(Element element) {
		return "true".equals(element.getAttributeNS(XSI, "nil"));
	}

	private static DocumentBuilder newBuilder() throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
		factory.setNamespaceAware(true);
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		DocumentBuilder builder = factory.newDocumentBuilder();
		// Errors are thrown, not printed
		builder.setErrorHandler(new ErrorHandler() {
			@Override
			public void warning(SAXParseException e) throws SAXException {
				throw e;
			}

			@Override
			public void error(SAXParseException e) throws SAXException {
				throw e;
			}

			@Override
			public void fatalError(SAXParseException e) throws SAXException {
				throw e;
			}
		});
		return builder;
	}

	private static void matchObject(JsonNode object, Element element, String path, List<String> errors) {
		Set<String> names = new TreeSet<>();
		for (Element child : children(element, null)) {
			names.add(child.getTagName());
		}
		for (Map.Entry<String, JsonNode> property : object.properties()) {
			String name = property.getKey();
			JsonNode value = property.getValue();
			names.remove(name);
			List<Element> found = children(element, name);
			String childPath = path + "/" + name;
			if (value.isArray()) {
				if (found.size() != value.size()) {
					errors.add("%s: %d element(s) for %d item(s)".formatted(childPath, found.size(), value.size()));
					continue;
				}
				for (int i = 0; i < found.size(); i++) {
					if (value.get(i).isArray()) {
						throw new IllegalArgumentException("No XML form for the array in an array " + childPath);
					}
					matchValue(value.get(i), found.get(i), childPath + "[" + i + "]", errors);
				}
			}
			else if (found.size() != 1) {
				errors.add("%s: %d element(s) for one value".formatted(childPath, found.size()));
			}
			else {
				matchValue(value, found.get(0), childPath, errors);
			}
		}
		if (!names.isEmpty()) {
			errors.add("%s: unexpected element(s) %s".formatted(path, names));
		}
	}

	private static void matchValue(JsonNode value, Element element, String path, List<String> errors) {
		if (value.isNull()) {
			if (!isNil(element) || element.hasChildNodes()) {
				errors.add(path + ": expected a nil element");
			}
			return;
		}
		if (isNil(element)) {
			errors.add(path + ": nil element for " + value);
			return;
		}
		if (value.isObject()) {
			matchObject(value, element, path, errors);
			return;
		}
		if (!children(element, null).isEmpty()) {
			errors.add(path + ": child elements for the value " + value);
			return;
		}
		String text = element.getTextContent();
		boolean same;
		if (value.isNumber()) {
			try {
				same = new BigDecimal(text).compareTo(value.decimalValue()) == 0;
			}
			catch (NumberFormatException e) {
				same = false;
			}
		}
		else {
			same = text.equals(value.asText());
		}
		if (!same) {
			errors.add("%s: '%s' for %s".formatted(path, text, value));
		}
	}

	private static List<Element> children(Element element, String name) {
		List<Element> children = new ArrayList<>();
		for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child instanceof Element childElement && (name == null || name.equals(childElement.getTagName()))) {
				children.add(childElement);
			}
		}
		return children;
	}
}
