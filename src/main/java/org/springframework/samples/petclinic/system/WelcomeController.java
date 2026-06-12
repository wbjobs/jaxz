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

package org.springframework.samples.petclinic.system;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.PetRepository;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.VisitRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
class WelcomeController {

	private final VisitRepository visits;

	private final PetRepository pets;

	public WelcomeController(VisitRepository visits, PetRepository pets) {
		this.visits = visits;
		this.pets = pets;
	}

	@GetMapping("/")
	public ModelAndView welcome() {
		List<Visit> todayVisits = this.visits.findByDate(LocalDate.now());

		List<Map<String, String>> appointments = todayVisits.stream().map(visit -> {
			Map<String, String> row = new HashMap<>();
			Pet pet = this.pets.findById(visit.getPetId());
			if (pet != null) {
				row.put("petName", pet.getName());
				Owner owner = pet.getOwner();
				row.put("ownerName", owner != null ? owner.getFirstName() + " " + owner.getLastName() : "");
			}
			else {
				row.put("petName", "");
				row.put("ownerName", "");
			}
			row.put("description", visit.getDescription() != null ? visit.getDescription() : "");
			return row;
		}).sorted(Comparator.comparing(row -> row.getOrDefault("petName", ""))).collect(Collectors.toList());

		ModelAndView mav = new ModelAndView("welcome");
		mav.addObject("appointments", appointments);
		return mav;
	}

}
