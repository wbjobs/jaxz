/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.visit;

/**
 * Read-only view of a {@link Visit} enriched with the pet name and owner name, used to
 * render the list of today's appointments on the home page.
 */
public class VisitInfo {

	private final String petName;

	private final String ownerFirstName;

	private final String ownerLastName;

	private final String description;

	public VisitInfo(String petName, String ownerFirstName, String ownerLastName, String description) {
		this.petName = petName;
		this.ownerFirstName = ownerFirstName;
		this.ownerLastName = ownerLastName;
		this.description = description;
	}

	public String getPetName() {
		return this.petName;
	}

	public String getOwnerFirstName() {
		return this.ownerFirstName;
	}

	public String getOwnerLastName() {
		return this.ownerLastName;
	}

	public String getDescription() {
		return this.description;
	}

}
