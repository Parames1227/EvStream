import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Switch } from "@/components/ui/switch";
import { Textarea } from "@/components/ui/textarea";
import {
  CreateEventRequest,
  CreateTicketTypeRequest,
  EventStatusEnum,
} from "@/domain/domain";
import { createEvent } from "@/lib/api";
import { AlertCircle, Plus, Ticket, Trash } from "lucide-react";
import { useState } from "react";
import { useAuth } from "react-oidc-context";
import { useNavigate } from "react-router";

interface TicketTypeData {
  name: string;
  price: number;
  totalAvailable: number;
  description: string;
}

const DashboardManageEventPage: React.FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();



  const [name, setName] = useState("");
  const [venue, setVenue] = useState("");

  const [eventStart, setEventStart] = useState("");
  const [eventEnd, setEventEnd] = useState("");

  const [bookingStart, setBookingStart] = useState("");
  const [bookingEnd, setBookingEnd] = useState("");

  const [error, setError] = useState<string | null>(null);

  const [ticketTypes, setTicketTypes] = useState<TicketTypeData[]>([]);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingIndex, setEditingIndex] = useState<number | null>(null);

  const [currentTicket, setCurrentTicket] = useState<TicketTypeData>({
    name: "",
    price: 0,
    totalAvailable: 0,
    description: "",
  });



  const handleSubmit = async () => {
    if (!user?.access_token) return;

    try {
      const request: CreateEventRequest = {
        name,
        venue,
        start: new Date(eventStart),
        end: new Date(eventEnd),
        salesStart: new Date(bookingStart),
        salesEnd: new Date(bookingEnd),
        status: EventStatusEnum.DRAFT,
        ticketTypes: ticketTypes.map(
          (t): CreateTicketTypeRequest => ({
            name: t.name,
            price: t.price,
            totalAvailable: t.totalAvailable,
            description: t.description,
          })
        ),
      };

      await createEvent(user.access_token, request);
      navigate("/dashboard/events");
    } catch (e) {
      setError("Error submitting event");
    }
  };

  return (
    <div className="min-h-screen bg-black text-white">
      <NavBar />

      <div className="container mx-auto max-w-2xl px-4 py-8 space-y-6">
        <h1 className="text-2xl font-bold">Create Event</h1>



        {/* Event Name */}
        <div>
          <Label className="text-white">Event Name</Label>
          <Input
            className="bg-gray-900 border-gray-700 text-white"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
        </div>

        {/* Venue */}
        <div>
          <Label className="text-white">Venue</Label>
          <Textarea
            className="bg-gray-900 border-gray-700 text-white"
            value={venue}
            onChange={(e) => setVenue(e.target.value)}
          />
        </div>

        {/* Event Timing */}
        <div>
          <Label className="text-white">Event Start</Label>
          <Input
            type="datetime-local"
            className="bg-gray-900 border-gray-700 text-white"
            value={eventStart}
            onChange={(e) => setEventStart(e.target.value)}
          />
        </div>

        <div>
          <Label className="text-white">Event End</Label>
          <Input
            type="datetime-local"
            className="bg-gray-900 border-gray-700 text-white"
            value={eventEnd}
            onChange={(e) => setEventEnd(e.target.value)}
          />
        </div>

        {/* Booking Timing */}
        <div>
          <Label className="text-white">Booking Start</Label>
          <Input
            type="datetime-local"
            className="bg-gray-900 border-gray-700 text-white"
            value={bookingStart}
            onChange={(e) => setBookingStart(e.target.value)}
          />
        </div>

        <div>
          <Label className="text-white">Booking End</Label>
          <Input
            type="datetime-local"
            className="bg-gray-900 border-gray-700 text-white"
            value={bookingEnd}
            onChange={(e) => setBookingEnd(e.target.value)}
          />
        </div>

        {/* Ticket Types */}
        <Card className="bg-gray-900 border-gray-700 text-white">
          <Dialog open={dialogOpen} onOpenChange={setDialogOpen}>
            <CardHeader>
              <div className="flex justify-between items-center">
                <CardTitle className="flex gap-2 items-center text-white">
                  <Ticket /> Ticket Types
                </CardTitle>

                <Button
                  type="button"
                  onClick={() => {
                    setEditingIndex(null);
                    setCurrentTicket({
                      name: "",
                      price: 0,
                      totalAvailable: 0,
                      description: "",
                    });
                    setDialogOpen(true);
                  }}
                >
                  <Plus /> Add Ticket Type
                </Button>
              </div>
            </CardHeader>

            <CardContent className="space-y-4">
              {ticketTypes.map((t, index) => (
                <div
                  key={index}
                  className="flex justify-between items-center bg-gray-800 p-3 rounded text-white"
                >
                  <div>
                    <div className="flex gap-3 items-center">
                      <p className="font-medium text-white">{t.name}</p>
                      <Badge>${t.price}</Badge>
                    </div>
                    <p className="text-gray-300 text-sm">
                      {t.totalAvailable} seats available
                    </p>
                  </div>

                  <div className="flex gap-3">
                    <Button
                      type="button"
                      variant="ghost"
                      onClick={() => {
                        setEditingIndex(index);
                        setCurrentTicket(t);
                        setDialogOpen(true);
                      }}
                    >
                      Edit
                    </Button>

                    <Button
                      type="button"
                      variant="ghost"
                      className="text-red-400"
                      onClick={() =>
                        setTicketTypes(
                          ticketTypes.filter((_, i) => i !== index)
                        )
                      }
                    >
                      <Trash />
                    </Button>
                  </div>
                </div>
              ))}
            </CardContent>

            {/* Dialog */}
            <DialogContent className="bg-gray-900 border-gray-700 text-white">
              <DialogHeader>
                <DialogTitle className="text-white">
                  {editingIndex !== null
                    ? "Edit Ticket Type"
                    : "Add Ticket Type"}
                </DialogTitle>
                <DialogDescription className="text-gray-300">
                  Enter ticket details below
                </DialogDescription>
              </DialogHeader>

              <div className="space-y-4">
                <div>
                  <Label className="text-white">Seat Type Name</Label>
                  <Input
                    value={currentTicket.name}
                    onChange={(e) =>
                      setCurrentTicket({
                        ...currentTicket,
                        name: e.target.value,
                      })
                    }
                    className="bg-gray-800 text-white border-gray-700"
                  />
                </div>

                <div>
                  <Label className="text-white">Price</Label>
                  <Input
                    type="number"
                    value={currentTicket.price}
                    onChange={(e) =>
                      setCurrentTicket({
                        ...currentTicket,
                        price: Number(e.target.value),
                      })
                    }
                    className="bg-gray-800 text-white border-gray-700"
                  />
                </div>

                <div>
                  <Label className="text-white">Total Available</Label>
                  <Input
                    type="number"
                    value={currentTicket.totalAvailable}
                    onChange={(e) =>
                      setCurrentTicket({
                        ...currentTicket,
                        totalAvailable: Number(e.target.value),
                      })
                    }
                    className="bg-gray-800 text-white border-gray-700"
                  />
                </div>

                <div>
                  <Label className="text-white">Description</Label>
                  <Textarea
                    value={currentTicket.description}
                    onChange={(e) =>
                      setCurrentTicket({
                        ...currentTicket,
                        description: e.target.value,
                      })
                    }
                    className="bg-gray-800 text-white border-gray-700"
                  />
                </div>
              </div>

              <DialogFooter>
                <Button
                  onClick={() => {
                    if (editingIndex !== null) {
                      const updated = [...ticketTypes];
                      updated[editingIndex] = currentTicket;
                      setTicketTypes(updated);
                    } else {
                      setTicketTypes([...ticketTypes, currentTicket]);
                    }

                    setDialogOpen(false);
                  }}
                >
                  Save
                </Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>
        </Card>

        {error && (
          <Alert>
            <AlertCircle />
            <AlertTitle>Error</AlertTitle>
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        )}

        <Button onClick={handleSubmit}>Submit</Button>
      </div>
    </div>
  );
};

export default DashboardManageEventPage;