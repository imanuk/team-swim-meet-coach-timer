# Entry list format

The app imports a plain-text entry list (Events tab, **Import a new list**, paste, **Check list**, **Use this list**). The **Share entry template** button exports your current list in exactly this format, which makes it the easiest starting point.

```
# comment lines start with a hash and are ignored
1	Female 9-11 50m Freestyle	F	Individual
Ava Sample
13	Female 9-11 4 x 50m Freestyle Relay	F	Team
Ava Sample / Bella Sample / Chloe Sample / Daisy Sample
```

- Each event is **one line**: event number, TAB, event name, TAB, `F`/`M`/`X`, TAB, `Individual` or `Team`.
- The **next line** lists the swimmers separated by ` / `. For relays this is the swim order, leg 1 first.
- Event names drive the behaviour: a name containing `Relay` is a relay; `4 x 50m` sets the number of legs; `Medley Relay` sets the stroke per leg; `Female` / `Male` plus an age band such as `12-13` or `16+` is how the swimmer swap list ranks likely replacements; `100m` and longer individual events can record a split every 50m.
- The pasted text format used by some meet managers (`1 <name> F 9 11 Individual`, then swimmers on the next line) is also accepted.

## Using an AI assistant to fill it in from a team sheet

Share the template file with a photo of the updated team sheet and ask the assistant to return the same file with the swimmers changed and nothing else. Check the result in the **Check list** step before using it.
