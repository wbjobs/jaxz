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

import java.util.Map;

import javax.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller for managing {@link PetType} entities (CRUD).
 */
@Controller
class PetTypeController {

	private static final String VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM = "pettypes/createOrUpdatePetTypeForm";

	private final PetTypeRepository petTypes;

	public PetTypeController(PetTypeRepository petTypes) {
		this.petTypes = petTypes;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@GetMapping("/pet-types")
	public String listPetTypes(Model model) {
		model.addAttribute("petTypes", this.petTypes.findAll());
		return "pettypes/petTypeList";
	}

	@GetMapping("/pet-types/new")
	public String initCreationForm(Map<String, Object> model) {
		PetType petType = new PetType();
		model.put("petType", petType);
		return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/pet-types/new")
	public String processCreationForm(@Valid PetType petType, BindingResult result) {
		if (result.hasErrors()) {
			return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
		}
		else {
			this.petTypes.save(petType);
			return "redirect:/pet-types";
		}
	}

	@GetMapping("/pet-types/{typeId}/edit")
	public String initUpdateForm(@PathVariable("typeId") int typeId, Model model) {
		PetType petType = this.petTypes.findById(typeId);
		model.addAttribute("petType", petType);
		return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/pet-types/{typeId}/edit")
	public String processUpdateForm(@Valid PetType petType, BindingResult result, @PathVariable("typeId") int typeId) {
		if (result.hasErrors()) {
			return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
		}
		else {
			petType.setId(typeId);
			this.petTypes.save(petType);
			return "redirect:/pet-types";
		}
	}

	@GetMapping("/pet-types/{typeId}/delete")
	public String deletePetType(@PathVariable("typeId") int typeId, Model model) {
		int petCount = this.petTypes.countPetsByTypeId(typeId);
		if (petCount > 0) {
			model.addAttribute("petTypes", this.petTypes.findAll());
			model.addAttribute("errorMessage", "Cannot delete this pet type because it is still used by pets.");
			return "pettypes/petTypeList";
		}
		else {
			PetType petType = this.petTypes.findById(typeId);
			this.petTypes.delete(petType);
			return "redirect:/pet-types";
		}
	}

}
