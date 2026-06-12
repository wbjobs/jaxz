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
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller for managing {@link PetType}s (create, read, update, delete).
 */
@Controller
class PetTypeController {

	private static final String VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM = "petTypes/createOrUpdatePetTypeForm";

	private final PetTypeRepository petTypes;

	private final PetRepository pets;

	public PetTypeController(PetTypeRepository petTypes, PetRepository pets) {
		this.petTypes = petTypes;
		this.pets = pets;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@InitBinder("petType")
	public void initPetTypeBinder(WebDataBinder dataBinder) {
		dataBinder.setValidator(new PetTypeValidator());
	}

	@GetMapping("/petTypes")
	public String showPetTypeList(Map<String, Object> model) {
		model.put("petTypes", this.petTypes.findAll());
		return "petTypes/petTypeList";
	}

	@GetMapping("/petTypes/new")
	public String initCreationForm(Map<String, Object> model) {
		model.put("petType", new PetType());
		return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/petTypes/new")
	public String processCreationForm(@Valid PetType petType, BindingResult result) {
		if (StringUtils.hasLength(petType.getName()) && isDuplicateName(petType)) {
			result.rejectValue("name", "duplicate", "already exists");
		}
		if (result.hasErrors()) {
			return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
		}
		this.petTypes.save(petType);
		return "redirect:/petTypes";
	}

	@GetMapping("/petTypes/{petTypeId}/edit")
	public String initUpdateForm(@PathVariable("petTypeId") int petTypeId, Model model) {
		model.addAttribute(this.petTypes.findById(petTypeId));
		return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/petTypes/{petTypeId}/edit")
	public String processUpdateForm(@Valid PetType petType, BindingResult result,
			@PathVariable("petTypeId") int petTypeId) {
		petType.setId(petTypeId);
		if (StringUtils.hasLength(petType.getName()) && isDuplicateName(petType)) {
			result.rejectValue("name", "duplicate", "already exists");
		}
		if (result.hasErrors()) {
			return VIEWS_PETTYPE_CREATE_OR_UPDATE_FORM;
		}
		this.petTypes.save(petType);
		return "redirect:/petTypes";
	}

	@PostMapping("/petTypes/{petTypeId}/delete")
	public String deletePetType(@PathVariable("petTypeId") int petTypeId, RedirectAttributes redirectAttributes) {
		PetType petType = this.petTypes.findById(petTypeId);
		if (petType == null) {
			redirectAttributes.addFlashAttribute("error", "Pet type not found");
			return "redirect:/petTypes";
		}
		if (this.pets.countPetsByTypeId(petTypeId) > 0) {
			redirectAttributes.addFlashAttribute("error",
					"Pet type '" + petType.getName() + "' is in use by existing pets and cannot be deleted");
			return "redirect:/petTypes";
		}
		this.petTypes.delete(petType);
		redirectAttributes.addFlashAttribute("message", "Pet type '" + petType.getName() + "' has been deleted");
		return "redirect:/petTypes";
	}

	private boolean isDuplicateName(PetType petType) {
		for (PetType existing : this.petTypes.findAll()) {
			boolean sameEntity = existing.getId() != null && existing.getId().equals(petType.getId());
			if (!sameEntity && existing.getName().equalsIgnoreCase(petType.getName())) {
				return true;
			}
		}
		return false;
	}

}
