package dto;

import java.util.List;

import com.zaurdadasov.model.Person;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class JobSearchResponse {

	private Person person;

	private List<String> links;

}
