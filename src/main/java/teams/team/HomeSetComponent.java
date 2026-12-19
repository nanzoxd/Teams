package teams.team;

import teams.Team;
import teams.Warp;
import teams.team.storage.team.TeamStorage;

import java.util.ArrayList;

public class HomeSetComponent extends SetTeamComponent<Warp> {

	@Override
	public void load(TeamStorage section) {
		load(section.getHomes());
	}

	@Override
	public void save(TeamStorage storage) {
		storage.setHomes(getConvertedList());
	}

	@Override
	public String getSectionHeading() {
		return "homes";
	}

	@Override
	public Warp fromString(String str) {
		String[] split = str.split(";");
		return new Warp(split);
	}

	@Override
	public String toString(Warp component) {
		return component.toString();
	}

	@Override
	public void add(Team team, Warp component) {
		super.add(team, component);
		team.getStorage().addHome(component);
	}

	@Override
	public void remove(Team team, Warp component) {
		super.remove(team, component);
		team.getStorage().removeHome(component);
	}


	public Warp get(String name) {
		for (Warp home : new ArrayList<>(set)) {
			if (home.getName().equalsIgnoreCase(name)) {
				return home;
			}
		}
		return null;
	}

}
