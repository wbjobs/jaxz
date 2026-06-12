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

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Test class for {@link PetTypeController}.
 */
@WebMvcTest(PetTypeController.class)
class PetTypeControllerTests {

	private static final int TEST_TYPE_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private PetTypeRepository petTypes;

	private PetType cat;

	@BeforeEach
	void setup() {
		cat = new PetType();
		cat.setId(TEST_TYPE_ID);
		cat.setName("cat");

		PetType dog = new PetType();
		dog.setId(2);
		dog.setName("dog");

		given(this.petTypes.findById(TEST_TYPE_ID)).willReturn(cat);
		given(this.petTypes.findAll()).willReturn(Arrays.asList(cat, dog));
	}

	@Test
	void testListPetTypes() throws Exception {
		mockMvc.perform(get("/pet-types")).andExpect(status().isOk()).andExpect(model().attributeExists("petTypes"))
				.andExpect(view().name("pettypes/petTypeList"));
	}

	@Test
	void testInitCreationForm() throws Exception {
		mockMvc.perform(get("/pet-types/new")).andExpect(status().isOk()).andExpect(model().attributeExists("petType"))
				.andExpect(view().name("pettypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testProcessCreationFormSuccess() throws Exception {
		mockMvc.perform(post("/pet-types/new").param("name", "fish")).andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/pet-types"));
	}

	@Test
	void testProcessCreationFormHasErrors() throws Exception {
		mockMvc.perform(post("/pet-types/new").param("name", "")).andExpect(status().isOk())
				.andExpect(model().attributeHasErrors("petType"))
				.andExpect(model().attributeHasFieldErrors("petType", "name"))
				.andExpect(view().name("pettypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testInitUpdateForm() throws Exception {
		mockMvc.perform(get("/pet-types/{typeId}/edit", TEST_TYPE_ID)).andExpect(status().isOk())
				.andExpect(model().attributeExists("petType"))
				.andExpect(model().attribute("petType", hasProperty("name", is("cat"))))
				.andExpect(view().name("pettypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testProcessUpdateFormSuccess() throws Exception {
		mockMvc.perform(post("/pet-types/{typeId}/edit", TEST_TYPE_ID).param("name", "kitten"))
				.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/pet-types"));
	}

	@Test
	void testProcessUpdateFormHasErrors() throws Exception {
		mockMvc.perform(post("/pet-types/{typeId}/edit", TEST_TYPE_ID).param("name", "")).andExpect(status().isOk())
				.andExpect(model().attributeHasErrors("petType"))
				.andExpect(model().attributeHasFieldErrors("petType", "name"))
				.andExpect(view().name("pettypes/createOrUpdatePetTypeForm"));
	}

	@Test
	void testDeletePetTypeSuccess() throws Exception {
		given(this.petTypes.countPetsByTypeId(TEST_TYPE_ID)).willReturn(0);
		mockMvc.perform(get("/pet-types/{typeId}/delete", TEST_TYPE_ID)).andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/pet-types"));
		verify(this.petTypes).delete(cat);
	}

	@Test
	void testDeletePetTypeBlockedByPets() throws Exception {
		given(this.petTypes.countPetsByTypeId(TEST_TYPE_ID)).willReturn(3);
		mockMvc.perform(get("/pet-types/{typeId}/delete", TEST_TYPE_ID)).andExpect(status().isOk())
				.andExpect(model().attributeExists("errorMessage")).andExpect(view().name("pettypes/petTypeList"));
		verify(this.petTypes, never()).delete(cat);
	}

}
