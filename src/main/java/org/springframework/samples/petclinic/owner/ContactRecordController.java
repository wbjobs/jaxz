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

import javax.validation.Valid;

import org.springframework.samples.petclinic.contactrecord.ContactRecord;
import org.springframework.samples.petclinic.contactrecord.ContactRecordRepository;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller for managing contact records of an owner.
 */
@Controller
class ContactRecordController {

	private final ContactRecordRepository contactRecords;

	public ContactRecordController(ContactRecordRepository contactRecords) {
		this.contactRecords = contactRecords;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@PostMapping("/owners/{ownerId}/contact-records/new")
	public String processNewContactRecordForm(@PathVariable("ownerId") int ownerId, @Valid ContactRecord contactRecord,
			BindingResult result) {
		if (result.hasErrors()) {
			return "redirect:/owners/" + ownerId;
		}
		else {
			contactRecord.setOwnerId(ownerId);
			this.contactRecords.save(contactRecord);
			return "redirect:/owners/" + ownerId;
		}
	}

	@PostMapping("/owners/{ownerId}/contact-records/{recordId}/delete")
	public String processDeleteContactRecord(@PathVariable("ownerId") int ownerId,
			@PathVariable("recordId") int recordId) {
		this.contactRecords.deleteById(recordId);
		return "redirect:/owners/" + ownerId;
	}

}
