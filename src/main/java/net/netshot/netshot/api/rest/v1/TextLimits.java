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
package net.netshot.netshot.api.rest.v1;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * The maximum lengths of the texts of the request bodies: what the database can store. A component of a request
 * declares its own with {@link Schema#maxLength()}, which the OpenAPI document gives, and which is checked when the body is
 * read (a longer text is refused with a 400 naming the property).
 */
public final class TextLimits {

	/** A name, a description, the comments of a task... */
	public static final int TEXT = 255;

	/** A folder, a URL, a path in a Vault instance, a search query. */
	public static final int LONG_TEXT = 1000;

	/** The context of a text rule. */
	public static final int RULE_CONTEXT = 10000;

	/** A secret of a credential set, in UTF-8 bytes: its encrypted text must fit in 255 characters. */
	public static final int SECRET = 159;

	/** A secret of a Vault instance, in UTF-8 bytes: its encrypted text must fit in 1000 characters. */
	public static final int VAULT_INSTANCE_SECRET = 719;

	/** A private key, in UTF-8 bytes: its encrypted text must fit in 5000 characters. */
	public static final int PRIVATE_KEY = 3711;

	/** No limit (what {@link Schema#maxLength()} gives when it isn't set). */
	static final int NONE = Integer.MAX_VALUE;

	private TextLimits() {
	}

	/**
	 * Gets the maximum length a property of a request declares.
	 *
	 * @param property the property (null: none)
	 * @return the maximum length, or {@link #NONE}
	 */
	static int of(BeanProperty property) {
		Schema schema = property == null ? null : property.getAnnotation(Schema.class);
		return schema == null ? NONE : schema.maxLength();
	}

	/**
	 * Checks the length of a secret, in UTF-8 bytes (it is encrypted before being stored).
	 *
	 * @param value the secret
	 * @param maxLength the maximum length
	 * @param ctxt the deserialization context
	 * @throws JsonMappingException if the secret is too long
	 */
	static void checkSecret(String value, int maxLength, DeserializationContext ctxt) throws JsonMappingException {
		if (maxLength != NONE && value.getBytes(StandardCharsets.UTF_8).length > maxLength) {
			ctxt.reportInputMismatch(Secret.class, "The secret is too long (at most %d bytes)", maxLength);
		}
	}

	/** Reads a text, refused when it is longer than its property declares. */
	static final class Deserializer extends StringDeserializer implements ContextualDeserializer {

		private static final long serialVersionUID = 7291840021946335510L;

		private final int maxLength;

		Deserializer() {
			this(NONE);
		}

		private Deserializer(int maxLength) {
			this.maxLength = maxLength;
		}

		@Override
		public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) {
			int length = of(property);
			return length == NONE ? StringDeserializer.instance : new Deserializer(length);
		}

		@Override
		public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
			String value = super.deserialize(p, ctxt);
			if (value != null && value.codePointCount(0, value.length()) > this.maxLength) {
				return ctxt.reportInputMismatch(this, "The text is too long (at most %d characters)", this.maxLength);
			}
			return value;
		}
	}
}
