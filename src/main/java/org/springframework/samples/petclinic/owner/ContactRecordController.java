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

import org.springframework.samples.petclinic.contact.ContactRecord;
import org.springframework.samples.petclinic.contact.ContactRecordRepository;
import org.springframework.samples.petclinic.visit.VisitRepository;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles creation of contact records that are logged against an owner. The add form is
 * embedded in the owner details page, so a successful submit redirects back to that page
 * and a validation error re-renders it with the error shown inline.
 */
@Controller
class ContactRecordController {

	private final ContactRecordRepository contactRecords;

	private final OwnerRepository owners;

	private final VisitRepository visits;

	public ContactRecordController(ContactRecordRepository contactRecords, OwnerRepository owners,
			VisitRepository visits) {
		this.contactRecords = contactRecords;
		this.owners = owners;
		this.visits = visits;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	/**
	 * Called before each and every @RequestMapping annotated method. Loads the owner with
	 * its existing contact records (and the visits of its pets) so the owner details page
	 * can be fully re-rendered, then prepares a fresh ContactRecord for the embedded
	 * form.
	 * @param ownerId the id of the owner
	 * @return a new ContactRecord bound to the form
	 */
	@ModelAttribute("contactRecord")
	public ContactRecord loadOwnerWithContactRecord(@PathVariable("ownerId") int ownerId, Map<String, Object> model) {
		Owner owner = this.owners.findById(ownerId);
		owner.setContactRecordsInternal(this.contactRecords.findByOwnerId(ownerId));
		for (Pet pet : owner.getPets()) {
			pet.setVisitsInternal(this.visits.findByPetId(pet.getId()));
		}
		model.put("owner", owner);
		return new ContactRecord();
	}

	// Spring MVC calls method loadOwnerWithContactRecord(...) before
	// processNewContactRecordForm is called
	@PostMapping("/owners/{ownerId}/contacts/new")
	public String processNewContactRecordForm(@Valid ContactRecord contactRecord, BindingResult result) {
		if (result.hasErrors()) {
			return "owners/ownerDetails";
		}
		else {
			this.contactRecords.save(contactRecord);
			return "redirect:/owners/{ownerId}";
		}
	}

}
