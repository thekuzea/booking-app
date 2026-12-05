import {Component, OnInit} from '@angular/core';

@Component({
  standalone: false,
  selector: 'app-welcome',
  templateUrl: './welcome.component.html',
  styleUrls: ['./welcome.component.css']
})
export class WelcomeComponent implements OnInit {

  public welcomeMessage: string = "Hello and welcome here. You book - we fly.";

  constructor() {
  }

  ngOnInit() {
  }

}
