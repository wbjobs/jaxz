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

package org.springframework.samples.petclinic.vet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Optional;

import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test class for the {@link VetScheduleController}
 */
@WebMvcTest(VetScheduleController.class)
class VetScheduleControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private VetRepository vets;

	private Vet james;

	private Vet helen;

	@BeforeEach
	void setup() {
		this.james = new Vet();
		this.james.setFirstName("James");
		this.james.setLastName("Carter");
		this.james.setId(1);
		this.helen = new Vet();
		this.helen.setFirstName("Helen");
		this.helen.setLastName("Leary");
		this.helen.setId(2);
		given(this.vets.findAll()).willReturn(Lists.newArrayList(this.james, this.helen));
		given(this.vets.findById(1)).willReturn(Optional.of(this.james));
		given(this.vets.findById(2)).willReturn(Optional.of(this.helen));
	}

	@Test
	void testShowScheduleForm() throws Exception {
		mockMvc.perform(get("/vets/schedules")).andExpect(status().isOk()).andExpect(model().attributeExists("vets"))
				.andExpect(model().attributeExists("days")).andExpect(view().name("vets/scheduleManagement"));
	}

	@Test
	void testSaveSchedules() throws Exception {
		mockMvc.perform(post("/vets/schedules").param("days", "1_3", "1_5")).andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/vets/schedules"));

		// one save per vet so that unchecking a previously-on-duty day persists
		verify(this.vets, times(2)).save(any(Vet.class));
	}

}
