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

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Test class for {@link PetTypeController}
 */
@WebMvcTest(PetTypeController.class)
class PetTypeControllerTests {

	private static final int TEST_PETTYPE_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private PetTypeRepository petTypes;

	@MockBean
	private PetRepository pets;

	private PetType dog;

	@BeforeEach
	void setup() {
		dog = new PetType();
		dog.setId(TEST_PETTYPE_ID);
		dog.setName("dog");
		given(this.petTypes.findById(TEST_PETTYPE_ID)).willReturn(dog);
		given(this.petTypes.findAll()).willReturn(Collections.singletonList(dog));
	}

	@Test
	void testShowPetTypeList() throws Exception {
		mockMvc.perform(get("/petTypes")).andExpect(status().isOk()).andExpect(model().attributeExists("petTypes"))
				.andExpect(view().name("petTypes/petTypeList"));
	}

	@Test
	void testInitCreationForm() throws Exception {
		mockMvc.perform(get("/petTypes/new")).andExpect(status().isOk()).andExpect(model().attributeExists("petType"))
				.andExpect(view().name("petTypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testProcessCreationFormSuccess() throws Exception {
		mockMvc.perform(post("/petTypes/new").param("name", "cat")).andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/petTypes"));
		verify(this.petTypes).save(any(PetType.class));
	}

	@Test
	void testProcessCreationFormHasErrors() throws Exception {
		mockMvc.perform(post("/petTypes/new").param("name", "")).andExpect(status().isOk())
				.andExpect(model().attributeHasErrors("petType"))
				.andExpect(model().attributeHasFieldErrors("petType", "name"))
				.andExpect(view().name("petTypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testProcessCreationFormDuplicate() throws Exception {
		mockMvc.perform(post("/petTypes/new").param("name", "dog")).andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("petType", "name"))
				.andExpect(model().attributeHasFieldErrorCode("petType", "name", "duplicate"))
				.andExpect(view().name("petTypes/createOrUpdatePetTypeForm"));
		verify(this.petTypes, never()).save(any(PetType.class));
	}

	@Test
	void testInitUpdateForm() throws Exception {
		mockMvc.perform(get("/petTypes/{petTypeId}/edit", TEST_PETTYPE_ID)).andExpect(status().isOk())
				.andExpect(model().attributeExists("petType"))
				.andExpect(model().attribute("petType", hasProperty("name", is("dog"))))
				.andExpect(view().name("petTypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testProcessUpdateFormSuccess() throws Exception {
		mockMvc.perform(post("/petTypes/{petTypeId}/edit", TEST_PETTYPE_ID).param("name", "dog"))
				.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/petTypes"));
		verify(this.petTypes).save(any(PetType.class));
	}

	@Test
	void testProcessUpdateFormHasErrors() throws Exception {
		mockMvc.perform(post("/petTypes/{petTypeId}/edit", TEST_PETTYPE_ID).param("name", ""))
				.andExpect(status().isOk()).andExpect(model().attributeHasErrors("petType"))
				.andExpect(model().attributeHasFieldErrors("petType", "name"))
				.andExpect(view().name("petTypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testProcessDeleteFormSuccess() throws Exception {
		given(this.pets.countPetsByTypeId(TEST_PETTYPE_ID)).willReturn(0);
		mockMvc.perform(post("/petTypes/{petTypeId}/delete", TEST_PETTYPE_ID)).andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/petTypes")).andExpect(flash().attributeExists("message"));
		verify(this.petTypes).delete(dog);
	}

	@Test
	void testProcessDeleteFormInUse() throws Exception {
		given(this.pets.countPetsByTypeId(TEST_PETTYPE_ID)).willReturn(3);
		mockMvc.perform(post("/petTypes/{petTypeId}/delete", TEST_PETTYPE_ID)).andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/petTypes")).andExpect(flash().attributeExists("error"));
		verify(this.petTypes, never()).delete(any(PetType.class));
	}

}
