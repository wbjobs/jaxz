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

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Juergen Hoeller
 * @author Mark Fisher
 * @author Ken Krebs
 * @author Arjen Poutsma
 */
@Controller
class VetController {

	private final VetRepository vets;

	public VetController(VetRepository clinicService) {
		this.vets = clinicService;
	}

	@GetMapping("/vets.html")
	public String showVetList(Map<String, Object> model) {
		// Here we are returning an object of type 'Vets' rather than a collection of Vet
		// objects so it is simpler for Object-Xml mapping
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vets.findAll());
		model.put("vets", vets);
		return "vets/vetList";
	}

	@GetMapping({ "/vets" })
	public @ResponseBody Vets showResourcesVetList() {
		// Here we are returning an object of type 'Vets' rather than a collection of Vet
		// objects so it is simpler for JSon/Object mapping
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vets.findAll());
		return vets;
	}

	@GetMapping("/vets/schedules")
	public String showScheduleList(Map<String, Object> model) {
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vets.findAll());
		model.put("vets", vets);
		return "vets/scheduleList";
	}

	@GetMapping("/vets/{vetId}/schedules/edit")
	public String initScheduleForm(@PathVariable("vetId") int vetId, Model model) {
		Vet vet = this.vets.findById(vetId);
		model.addAttribute("vet", vet);
		List<Integer> allDays = new ArrayList<>();
		for (int i = 1; i <= 7; i++) {
			allDays.add(i);
		}
		model.addAttribute("allDays", allDays);
		return "vets/scheduleForm";
	}

	@PostMapping("/vets/{vetId}/schedules/edit")
	public String processScheduleForm(@PathVariable("vetId") int vetId,
			@RequestParam(value = "workDays", required = false) List<Integer> workDays) {
		Vet vet = this.vets.findById(vetId);
		vet.setWorkDays(workDays != null ? workDays : new ArrayList<>());
		this.vets.save(vet);
		return "redirect:/vets/schedules";
	}

}
