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

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for managing veterinarians' weekly duty schedules. Presents a single grid
 * page where an administrator can toggle, for every vet, which weekdays they are on duty.
 * By default no vet is on duty (the {@code vet_schedules} table starts empty).
 */
@Controller
class VetScheduleController {

	/**
	 * Weekday columns shown in the grid, keyed by ISO-8601 day-of-week number (1 = Monday
	 * ... 7 = Sunday). A {@link LinkedHashMap} keeps them in Monday-to-Sunday order.
	 */
	private static final Map<Integer, String> WEEKDAYS;

	static {
		Map<Integer, String> days = new LinkedHashMap<>();
		days.put(1, "Mon");
		days.put(2, "Tue");
		days.put(3, "Wed");
		days.put(4, "Thu");
		days.put(5, "Fri");
		days.put(6, "Sat");
		days.put(7, "Sun");
		WEEKDAYS = days;
	}

	private final VetRepository vets;

	public VetScheduleController(VetRepository clinicService) {
		this.vets = clinicService;
	}

	@GetMapping("/vets/schedules")
	public String showScheduleForm(Map<String, Object> model) {
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vets.findAll());
		model.put("vets", vets);
		model.put("days", WEEKDAYS);
		return "vets/scheduleManagement";
	}

	@PostMapping("/vets/schedules")
	public String saveSchedules(@RequestParam(name = "days", required = false) List<String> selected) {
		// Group the submitted "<vetId>_<dayOfWeek>" checkbox values by vet. Vets with no
		// checked box are simply absent from the map and end up with an empty schedule.
		Map<Integer, Set<Integer>> daysByVet = new HashMap<>();
		if (selected != null) {
			for (String token : selected) {
				int separator = token.indexOf('_');
				Integer vetId = Integer.valueOf(token.substring(0, separator));
				Integer dayOfWeek = Integer.valueOf(token.substring(separator + 1));
				daysByVet.computeIfAbsent(vetId, key -> new HashSet<>()).add(dayOfWeek);
			}
		}
		// Rebuild every vet's schedule from scratch so that unchecking persists.
		for (Vet stub : this.vets.findAll()) {
			Vet vet = this.vets.findById(stub.getId())
					.orElseThrow(() -> new IllegalStateException("Vet not found: " + stub.getId()));
			vet.setScheduleDays(daysByVet.getOrDefault(vet.getId(), new HashSet<>()));
			this.vets.save(vet);
		}
		return "redirect:/vets/schedules";
	}

}
