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

package org.springframework.samples.petclinic.owner;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.samples.petclinic.contact.ContactRecordRepository;
import org.springframework.samples.petclinic.visit.VisitRepository;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test class for {@link ContactRecordController}
 */
@WebMvcTest(ContactRecordController.class)
class ContactRecordControllerTests {

	private static final int TEST_OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ContactRecordRepository contactRecords;

	@MockBean
	private OwnerRepository owners;

	@MockBean
	private VisitRepository visits;

	@BeforeEach
	void init() {
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(new Owner());
	}

	@Test
	void testProcessNewContactRecordFormSuccess() throws Exception {
		mockMvc.perform(post("/owners/{ownerId}/contacts/new", TEST_OWNER_ID).param("ownerId", "1")
				.param("date", "2015-02-12").param("description", "Contact Description"))
				.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/owners/{ownerId}"));
	}

	@Test
	void testProcessNewContactRecordFormHasErrors() throws Exception {
		mockMvc.perform(
				post("/owners/{ownerId}/contacts/new", TEST_OWNER_ID).param("ownerId", "1").param("date", "2015-02-12"))
				.andExpect(model().attributeHasErrors("contactRecord")).andExpect(status().isOk())
				.andExpect(view().name("owners/ownerDetails"));
	}

}
